<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class vacancy
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'general.php';
        require_once 'school.php';
        require_once 'subject.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'stream.php';
        require_once 'course.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function createPrimeSchoolVacancy($vacancyType, $vacancyTitle, $vacancyDescription,
                                             $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId,
                                             $vacancySubjectId, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $schoolId, $userId,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy (type,title,description,stream_id,course_id,course_year_id,subject_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,
            vacancy_has_image,vacancy_image_link,vacancy_latitude,vacancy_longitude,is_deleted,is_closed,number_of_applicants,
            date_created,date_modified,date_closed) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $isDeleted = 0;
            $numberOfApplicants = 0;

            $school = new school();
            $schoolLat = $school->getPrimeSchoolLatFromSchoolId($schoolId);
            $schoolLan = $school->getPrimeSchoolLanFromSchoolId($schoolId);

            $randAddLat = mt_rand(10, 100) / 1000000;
            $randAddLan = mt_rand(10, 100) / 1000000;

            /* Prevents overlap of markers */

            $vacancyLat = $schoolLat + $randAddLat;
            $vacancyLan = $schoolLan + $randAddLan;

            $stmt->bind_param("sssiiiiddiissiisddiiisss", $vacancyType, $vacancyTitle, $vacancyDescription, $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId, $vacancySubjectId,
                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime,
                $vacancyNumberOfHours, $vacancyHasImage, $vacancyImageLink,
                $vacancyLat, $vacancyLan, $isDeleted, $isClosed, $numberOfApplicants,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $vacancyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO vacancy_prime_school (vacancy_id,prime_school_id,created_by_user_prime_id,
                created_by_user_account_id,created_by_user_sub_account_type,closed_by_user_prime_id,
                closed_by_user_account_id,closed_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiisiis", $vacancyId, $schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType, $userPrimeId,
                    $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
                $stmt->execute();
                $stmt->close();
                $this->notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                    $vacancyCourseYearId, $vacancySubjectId,
                    $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                    $vacancyStartTime, $vacancyEndTime, $vacancyLat,
                    $vacancyLan, $schoolId, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function createGuestSchoolVacancy($vacancyType, $vacancyTitle, $vacancyDescription,
                                             $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId,
                                             $vacancySubjectId, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $guestSchoolId, $userId,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy (type,title,description,stream_id,course_id,course_year_id,subject_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,vacancy_has_image,vacancy_image_link,
            vacancy_latitude,vacancy_longitude,is_deleted,is_closed,number_of_applicants,
            date_created,date_modified,date_closed) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $isDeleted = 0;
            $numberOfApplicants = 0;

            $school = new school();
            $schoolLat = $school->getGuestSchoolLatFromGuestSchoolId($guestSchoolId);
            $schoolLan = $school->getGuestSchoolLanFromGuestSchoolId($guestSchoolId);

            $randAddLat = mt_rand(10, 100) / 1000000;
            $randAddLan = mt_rand(10, 100) / 1000000;

            /* Prevents overlap of markers */

            $vacancyLat = $schoolLat + $randAddLat;
            $vacancyLan = $schoolLan + $randAddLan;

            $stmt->bind_param("sssiiiiddiissiisddiiisss", $vacancyType, $vacancyTitle, $vacancyDescription, $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId, $vacancySubjectId,
                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime,
                $vacancyNumberOfHours, $vacancyHasImage, $vacancyImageLink,
                $vacancyLat, $vacancyLan, $isDeleted, $isClosed, $numberOfApplicants,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $vacancyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO vacancy_guest_school (vacancy_id,guest_school_id,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,closed_by_user_prime_id,
            closed_by_user_account_id,closed_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiisiis", $vacancyId, $guestSchoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType, $userPrimeId,
                    $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
                $stmt->execute();
                $stmt->close();
                $this->notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                    $vacancyCourseYearId, $vacancySubjectId,
                    $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                    $vacancyStartTime, $vacancyEndTime, $vacancyLat,
                    $vacancyLan, $guestSchoolId, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function createGuestParentVacancy($vacancyType, $vacancyTitle, $vacancyDescription,
                                             $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId,
                                             $vacancySubjectId, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $vacancyLongitude, $vacancyLatitude, $userId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy (type,title,description,stream_id,course_id,course_year_id,subject_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,
            vacancy_has_image,vacancy_image_link,vacancy_latitude,vacancy_longitude,is_deleted,is_closed,number_of_applicants,
            date_created,date_modified,date_closed) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $isDeleted = 0;
            $numberOfApplicants = 0;

            /*Dummy*/
            $schoolId = 0;
            $userPrimeId = 0;
            $userAccountId = 0;
            $userSubAccountType = "Guest";

            $stmt->bind_param("sssiiiiiiiissiisddiiisss", $vacancyType, $vacancyTitle, $vacancyDescription, $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId, $vacancySubjectId,
                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime,
                $vacancyNumberOfHours, $vacancyHasImage, $vacancyImageLink,
                $vacancyLatitude, $vacancyLongitude, $isDeleted, $isClosed, $numberOfApplicants,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $vacancyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO vacancy_guest_parent (vacancy_id,created_by_user_id) VALUES (?,?);");
                $stmt->bind_param("ii", $vacancyId, $userId);
                $stmt->execute();
                $stmt->close();
                $this->notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                    $vacancyCourseYearId, $vacancySubjectId,
                    $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                    $vacancyStartTime, $vacancyEndTime, $vacancyLatitude,
                    $vacancyLongitude, $schoolId, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function updatePrimeSchoolVacancy($vacancyId, $vacancyTitle, $vacancyDescription,
                                             $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $isDeleted)
    {
        if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
            return true;
        } else {
            if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromVacancyId($vacancyId, $isDeleted)) {
                        $this->notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE vacancy SET title=?, description=?, salary_per_lecture_minimum=?,
                        salary_per_lecture_maximum=?,exp_years_min=?,exp_years_max=?,start_time=?,end_time=?,number_of_hours=?,
                        vacancy_has_image=?,vacancy_image_link=?,date_modified=? WHERE vacancy_id= ?;");
                        $dateModified = getServerTimeComplete();
                        $stmt->bind_param("ssiiiissiissi", $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                            $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours,
                            $vacancyHasImage, $vacancyImageLink, $dateModified, $vacancyId);
                        if ($stmt->execute()) {
                            $stmt->close();
                            $this->notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                $vacancyEndTime, $vacancyNumberOfHours);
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
            }
        }
    }

    public function updateGuestSchoolVacancy($vacancyId, $vacancyTitle, $vacancyDescription,
                                             $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $isDeleted)
    {
        if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
            return false;
        } else {
            if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromVacancyId($vacancyId, $isDeleted)) {
                        $this->notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE vacancy SET title=?, description=?, salary_per_lecture_minimum=?,
                        salary_per_lecture_maximum=?,exp_years_min=?,exp_years_max=?,start_time=?,end_time=?,number_of_hours=?,
                        vacancy_has_image=?,vacancy_image_link=?,date_modified=? WHERE vacancy_id= ?;");
                        $dateModified = getServerTimeComplete();
                        $stmt->bind_param("ssiiiissiissi", $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                            $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours,
                            $vacancyHasImage, $vacancyImageLink, $dateModified, $vacancyId);
                        if ($stmt->execute()) {
                            $stmt->close();
                            $this->notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                $vacancyEndTime, $vacancyNumberOfHours);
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
            }
        }
    }

    public function updateGuestParentVacancy($vacancyId, $vacancyTitle, $vacancyDescription,
                                             $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                             $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                             $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                             $vacancyImageLink, $isDeleted)
    {
        if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
            return false;
        } else {
            if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromVacancyId($vacancyId, $isDeleted)) {
                        $this->notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE vacancy SET title = ?, description = ?, salary_per_lecture_minimum = ?,
                        salary_per_lecture_maximum = ?,exp_years_min = ?,exp_years_max = ?,start_time = ?,end_time = ?,number_of_hours = ?,
                        vacancy_has_image = ?,vacancy_image_link = ?,date_modified = ? WHERE vacancy_id = ?;");
                        $dateModified = getServerTimeComplete();
                        $stmt->bind_param("ssiiiissiissi", $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                            $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours,
                            $vacancyHasImage, $vacancyImageLink, $dateModified, $vacancyId);
                        if ($stmt->execute()) {
                            $stmt->close();
                            $this->notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                $vacancyEndTime, $vacancyNumberOfHours);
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
            }
        }
    }

    private function setIsDeletedFromVacancyId($vacancyId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy SET is_deleted = ?,date_modified = ? 
            WHERE vacancy.vacancy_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $vacancyId);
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

    public function closeVacancy($vacancyId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
            return false;
        } else {
            if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                return false;
            } else {
                $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
                $isClosed = 1;
                switch (strtolower($vacancyType)) {
                    case "prime_school": {
                        if ($this->setIsClosedFromVacancyId($vacancyId, $isClosed)) {
                            $stmt = $this->con->prepare("UPDATE vacancy_prime_school SET closed_by_user_prime_id = ?,closed_by_user_account_id = ?,
                            closed_by_user_sub_account_type = ?,date_modified = ? WHERE vacancy_prime_school.vacancy_id = ?;");
                            $dateModified = getServerTimeComplete();
                            $stmt->bind_param("iissi", $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $vacancyId);
                            if ($stmt->execute()) {
                                $stmt->close();
                                $this->notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType);
                                return true;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                        break;

                    case "prime_student": {
                        if ($this->setIsClosedFromVacancyId($vacancyId, $isClosed)) {
                            $this->notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType);
                            return true;
                        } else {
                            return false;
                        }
                    }
                        break;

                    case "prime_guardian": {
                        if ($this->setIsClosedFromVacancyId($vacancyId, $isClosed)) {
                            $this->notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType);
                            return true;
                        } else {
                            return false;
                        }
                    }
                        break;

                    case "guest_school": {
                        if ($this->setIsClosedFromVacancyId($vacancyId, $isClosed)) {
                            $stmt = $this->con->prepare("UPDATE vacancy_guest_school SET closed_by_user_prime_id = ?,closed_by_user_account_id = ?,
                            closed_by_user_sub_account_type = ?,date_modified = ? WHERE vacancy_guest_school.vacancy_id = ?;");
                            $dateModified = getServerTimeComplete();
                            $stmt->bind_param("iissi", $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $vacancyId);
                            if ($stmt->execute()) {
                                $stmt->close();
                                $this->notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType);
                                return true;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                        break;
                    case "guest_parent": {
                        if ($this->setIsClosedFromVacancyId($vacancyId, $isClosed)) {
                            $this->notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType);
                            return true;
                        } else {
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
        }
    }

    private function setIsClosedFromVacancyId($vacancyId, $isClosed)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy SET is_closed = ?,date_modified = ? 
            WHERE vacancy.vacancy_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isClosed, $dateModified, $vacancyId);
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

    private function getVacancyTypeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT type FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyType);
                $stmt->fetch();
                $stmt->close();
                return $vacancyType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfUserIdExistsInJobProfile($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT job_profile_id FROM job_profile WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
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


    public function listOfSchoolVacancies($schoolId, $userId, $isPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfSchoolVacancies = "select vacancy_id from vacancy_prime_school where prime_school_id = $schoolId;";
            $resultListOfSchoolVacancies = mysqli_query($this->con, $queryListOfSchoolVacancies);
            $responseListOfSchoolVacancies = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                if ($vacancy->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    $vacancyIsClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);
                    if ($vacancyIsClosed > 0) {
                        /*Do nothing*/
                    } else {
                        $vacancyCreatedByUserPrimeId = $vacancy->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyCreatedByUserAccountId = $vacancy->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyCreatedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                        $vacancyCreatedByAbb = $user->getOfficialUserAbb($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                        $vacancyCreatedByHasImage = $user->getOfficialUserHasPic($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                        $vacancyCreatedByImageLink = $user->getOfficialUserPic($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);


                        $vacancyCircleColor = $vacancy->getVacancyCircleColor($vacancyId);
                        $vacancyTitle = $vacancy->getTitleFromVacancyId($vacancyId);
                        $vacancyDescription = $vacancy->getDescriptionFromVacancyId($vacancyId);
                        $vacancyStreamId = $vacancy->getStreamIdFromVacancyId($vacancyId);
                        $vacancyCourseId = $vacancy->getCourseIdFromVacancyId($vacancyId);
                        $vacancyCourseYearId = $vacancy->getCourseYearIdFromVacancyId($vacancyId);
                        $vacancySubjectId = $vacancy->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                        $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                        $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                        $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                        $vacancyExpYearsMin = $vacancy->getExpYearsMinFromVacancyId($vacancyId);
                        $vacancyExpYearsMax = $vacancy->getExpYearsMaxFromVacancyId($vacancyId);
                        $vacancyStartTime = $vacancy->getStartTimeFromVacancyId($vacancyId);
                        $vacancyEndTime = $vacancy->getEndTimeFromVacancyId($vacancyId);
                        $vacancyNumberOfHours = $vacancy->getNumberOfHoursFromVacancyId($vacancyId);
                        $vacancyHasImage = $vacancy->getVacancyHasImageFromVacancyId($vacancyId);
                        $vacancyImageLink = $vacancy->getVacancyImageLinkFromVacancyId($vacancyId);
                        $vacancyLatitude = $vacancy->getVacancyLatitudeFromVacancyId($vacancyId);
                        $vacancyLongitude = $vacancy->getVacancyLongitudeFromVacancyId($vacancyId);
                        $vacancyNumberOfApplicants = $vacancy->getNumberOfApplicantsFromVacancyId($vacancyId);
                        $vacancyDateCreated = getTimeAgo($vacancy->getDateCreatedFromVacancyId($vacancyId));

                        $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                        $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                        $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                        $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $vacancyLocalAddress = $vacancy->getLocalAddressFromVacancyId($vacancyId);

                        $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                        $vacancyStartTime = new DateTime($vacancyStartTime);
                        $vacancyStartTime = $vacancyStartTime->format('g:i a');

                        $vacancyEndTime = new DateTime($vacancyEndTime);
                        $vacancyEndTime = $vacancyEndTime->format('g:i a');

                        $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                        $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                        $distance = "";

                        $isCreator = $vacancy->isUserCreatorOfTheVacancyFromVacancyId($vacancyId, $userId, $isPrime,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if ($isCreator > 0) {
                            $hasAppliedToTheVacancy = 0;
                        } else {
                            $hasAppliedToTheVacancy = $vacancy->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                            if ($hasAppliedToTheVacancy) {
                                $hasAppliedToTheVacancy = 1;
                            } else {
                                $hasAppliedToTheVacancy = 0;
                            }
                        }

                        array_push($responseListOfSchoolVacancies, array(
                            '1' => $vacancyId, // vacancy_id
                            '2' => $vacancyCreatedByName, // vacancy_created_by_name
                            '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                            '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                            '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                            '6' => $vacancyCircleColor, // $vacancyCircleColor

                            '7' => $vacancyTitle, // vacancy_title
                            '8' => $vacancyDescription, // vacancy_description
                            '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                            'a' => $vacancySubjectTitle, // vacancy_subject_title

                            'b' => $salaryTag, // $salaryTag
                            'c' => $expTag, // $expTag
                            'd' => $timeTag, // $timeTag

                            'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                            'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                            'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                            'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                            'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                            'j' => $distance, // distance

                            'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                            'l' => $vacancyDateCreated, // vacancy_date_created
                            'm' => $hasAppliedToTheVacancy,
                            'o' => $vacancyLocalAddress,
                            'z' => $isCreator
                        ));
                    }
                }
            }
            if (isset($responseListOfSchoolVacancies)) {
                return $responseListOfSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapAllNearestVacancies($userId, $userLat, $userLan)
    {
        $course = new course();
        $subject = new subject();
        $vacancy = new vacancy();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND is_closed = $isClosed ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $responseAllSchools = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];

                $vacancyId = intval($vacancyId);
                $vacancyCourseId = intval($vacancyCourseId);
                $vacancySubjectId = intval($vacancySubjectId);

                $hasAppliedToTheVacancy = $vacancy->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $salaryTag = round(($vacancySalaryPerLectureMinimum + $vacancySalaryPerLectureMaximum) / 2, 0) . " ₹";
                // "Sal - " . $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹" . ", Cr - " . $vacancyCourseTitle . ", Sub - " . $vacancySubjectTitle

                if ($hasAppliedToTheVacancy > 0) {
                    /*Do nothing*/
                } else {
                    array_push($responseAllSchools, array(
                        '1' => $vacancyId,
                        '2' => $vacancyCourseId,
                        '3' => 0, // Is prime
                        '4' => "Sub - " . $vacancySubjectTitle,
                        '5' => 0, // Is coaching
                        '6' => $salaryTag,
                        '7' => $vacancyLatitude,
                        '8' => $vacancyLongitude,
                        '9' => $courseImageLink
                    ));
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapStreamNearestVacancies($userId, $userLat, $userLan, $streamId)
    {
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND is_closed = $isClosed ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $responseAllSchools = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyStreamId = intval($row['stream_id']);
                if ($vacancyStreamId == $streamId) {
                    $vacancyTitle = $row['title'];
                    $vacancyCourseId = intval($row['course_id']);
                    $vacancySubjectId = intval($row['subject_id']);
                    $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                    $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                    $vacancyLatitude = $row['vacancy_latitude'];
                    $vacancyLongitude = $row['vacancy_longitude'];

                    $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                    if ($hasAppliedToTheVacancy) {
                        $hasAppliedToTheVacancy = 1;
                    } else {
                        $hasAppliedToTheVacancy = 0;
                    }

                    $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                    $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                    if ($hasAppliedToTheVacancy > 0) {
                        /*Do nothing*/
                    } else {
                        array_push($responseAllSchools, array(
                            '1' => $vacancyId,
                            '2' => $vacancyCourseId,
                            '3' => 0, // Is prime
                            '4' => "Sal - " . $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹" . ", Cr - " . $vacancyCourseTitle . ", Sub - " . $vacancySubjectTitle,
                            '5' => 0, // Is coaching
                            '6' => $vacancyTitle,
                            '7' => $vacancyLatitude,
                            '8' => $vacancyLongitude,
                            '9' => $courseImageLink
                        ));
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapCourseNearestVacancies($userId, $userLat, $userLan, $courseId)
    {
        $subject = new subject();
        $course = new course();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND is_closed = $isClosed ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $responseAllSchools = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyCourseId = intval($row['course_id']);
                if ($vacancyCourseId == $courseId) {
                    $vacancyTitle = $row['title'];
                    $vacancySubjectId = intval($row['subject_id']);
                    $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                    $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                    $vacancyLatitude = $row['vacancy_latitude'];
                    $vacancyLongitude = $row['vacancy_longitude'];


                    $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                    if ($hasAppliedToTheVacancy) {
                        $hasAppliedToTheVacancy = 1;
                    } else {
                        $hasAppliedToTheVacancy = 0;
                    }

                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                    $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                    $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                    if ($hasAppliedToTheVacancy > 0) {
                        /*Do nothing*/
                    } else {
                        array_push($responseAllSchools, array(
                            '1' => $vacancyId,
                            '2' => $vacancyCourseId,
                            '3' => 0, // Is prime
                            '4' => "Sal - " . $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹" . ", Cr - " . $vacancyCourseTitle . ", Sub - " . $vacancySubjectTitle,
                            '5' => 0, // Is coaching
                            '6' => $vacancyTitle,
                            '7' => $vacancyLatitude,
                            '8' => $vacancyLongitude,
                            '9' => $courseImageLink
                        ));
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapMySubjectsNearestVacancies($userId, $userLat, $userLan)
    {
        $user = new user();
        $course = new course();
        $subject = new subject();
        $responseAllSchools = array();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            if ($user->getHasJoProfileFromUserId($userId) > 0) {
                $queryListOfVacancies = "SELECT
                *, (
                6371 * acos (
                cos ( radians($userLat) )
                * cos( radians( vacancy_latitude ) )
                * cos( radians( vacancy_longitude ) - radians($userLan) )
                + sin ( radians($userLat) )
                * sin( radians( vacancy_latitude ) )
                )
                ) AS distance
                FROM vacancy
                HAVING distance < 50 AND is_deleted = $isDeleted
                AND is_closed = $isClosed ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);

                while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                    $vacancyId = intval($row['vacancy_id']);
                    $vacancySubjectId = intval($row['subject_id']);
                    $jobProfileId = $this->getJobProfileIdFromUserId($userId);
                    if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $vacancyTitle = $row['title'];
                        $vacancyCourseId = intval($row['course_id']);
                        $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                        $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                        $vacancyLatitude = $row['vacancy_latitude'];
                        $vacancyLongitude = $row['vacancy_longitude'];

                        $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                        if ($hasAppliedToTheVacancy) {
                            $hasAppliedToTheVacancy = 1;
                        } else {
                            $hasAppliedToTheVacancy = 0;
                        }

                        $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                        $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                        if ($hasAppliedToTheVacancy > 0) {
                            /*Do nothing*/
                        } else {
                            array_push($responseAllSchools, array(
                                '1' => $vacancyId,
                                '2' => $vacancyCourseId,
                                '3' => 0, // Is prime
                                '4' => "Sal - " . $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹" . ", Cr - " . $vacancyCourseTitle . ", Sub - " . $vacancySubjectTitle,
                                '5' => 0, // Is coaching
                                '6' => $vacancyTitle,
                                '7' => $vacancyLatitude,
                                '8' => $vacancyLongitude,
                                '9' => $courseImageLink
                            ));
                        }
                    }
                }
                if (isset($responseAllSchools)) {
                    return $responseAllSchools;
                } else {
                    return false;
                }
            } else {
                return $responseAllSchools;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllNearestVacancies($userId, $userLat, $userLong)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND is_closed = $isClosed ORDER BY distance asc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = intval($row['stream_id']);
                $vacancyCourseId = intval($row['course_id']);
                $vacancyCourseYearId = intval($row['course_year_id']);
                $vacancySubjectId = intval($row['subject_id']);
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);

                $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $distance = $general->distanceBetweenTwoPoints($userLat, $userLong,
                    $vacancyLatitude, $vacancyLongitude);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                array_push($response, array(
                    '1' => $vacancyId, // vacancy_id
                    '2' => $vacancyCreatedByName, // vacancy_created_by_name
                    '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                    '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                    '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                    '6' => $vacancyCircleColor, // $vacancyCircleColor

                    '7' => $vacancyTitle, // vacancy_title
                    '8' => $vacancyDescription, // vacancy_description
                    '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                    'a' => $vacancySubjectTitle, // vacancy_subject_title

                    'b' => $salaryTag, // $salaryTag
                    'c' => $expTag, // $expTag
                    'd' => $timeTag, // $timeTag

                    'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                    'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                    'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                    'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                    'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                    'j' => $distance, // distance

                    'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                    'l' => $vacancyDateCreated, // vacancy_date_created
                    'm' => $hasAppliedToTheVacancy
                ));
            }
            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStreamNearestVacancies($userId, $userLat, $userLong, $streamId)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND stream_id = $streamId AND is_closed = $isClosed ORDER BY distance asc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = intval($streamId);
                $vacancyCourseId = intval($row['course_id']);
                $vacancyCourseYearId = intval($row['course_year_id']);
                $vacancySubjectId = intval($row['subject_id']);
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyLocalAddress = $row['local_address'];

                $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $distance = $general->distanceBetweenTwoPoints($userLat, $userLong, $vacancyLatitude, $vacancyLongitude);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                array_push($response, array(
                    '1' => $vacancyId, // vacancy_id
                    '2' => $vacancyCreatedByName, // vacancy_created_by_name
                    '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                    '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                    '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                    '6' => $vacancyCircleColor, // $vacancyCircleColor

                    '7' => $vacancyTitle, // vacancy_title
                    '8' => $vacancyDescription, // vacancy_description
                    '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                    'a' => $vacancySubjectTitle, // vacancy_subject_title

                    'b' => $salaryTag, // $salaryTag
                    'c' => $expTag, // $expTag
                    'd' => $timeTag, // $timeTag

                    'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                    'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                    'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                    'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                    'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                    'j' => $distance, // distance

                    'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                    'l' => $vacancyDateCreated, // vacancy_date_created
                    'm' => $hasAppliedToTheVacancy,
                    'o' => $vacancyLocalAddress
                ));
            }
            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCourseNearestVacancies($userId, $userLat, $userLong, $courseId)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND stream_id = $courseId AND is_closed = $isClosed ORDER BY distance asc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = intval($row['stream_id']);
                $vacancyCourseId = intval($courseId);
                $vacancyCourseYearId = intval($row['course_year_id']);
                $vacancySubjectId = intval($row['subject_id']);
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyLocalAddress = $row['local_address'];

                $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $distance = $general->distanceBetweenTwoPoints($userLat, $userLong, $vacancyLatitude, $vacancyLongitude);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                array_push($response, array(
                    '1' => $vacancyId, // vacancy_id
                    '2' => $vacancyCreatedByName, // vacancy_created_by_name
                    '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                    '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                    '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                    '6' => $vacancyCircleColor, // $vacancyCircleColor

                    '7' => $vacancyTitle, // vacancy_title
                    '8' => $vacancyDescription, // vacancy_description
                    '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                    'a' => $vacancySubjectTitle, // vacancy_subject_title

                    'b' => $salaryTag, // $salaryTag
                    'c' => $expTag, // $expTag
                    'd' => $timeTag, // $timeTag

                    'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                    'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                    'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                    'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                    'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                    'j' => $distance, // distance

                    'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                    'l' => $vacancyDateCreated, // vacancy_date_created
                    'm' => $hasAppliedToTheVacancy,
                    'o' => $vacancyLocalAddress
                ));
            }
            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCourseYearNearestVacancies($userId, $userLat, $userLong, $courseYearId)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        try {
            $queryListOfVacancies = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted
            AND course_year_id = $courseYearId
            ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = intval($row['vacancy_id']);
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = intval($row['stream_id']);
                $vacancyCourseId = intval($row['course_id']);
                $vacancyCourseYearId = intval($row['course_year_id']);
                $vacancySubjectId = intval($row['subject_id']);
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyLocalAddress = $row['local_address'];

                $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $distance = $general->distanceBetweenTwoPoints($userLat, $userLong, $vacancyLatitude, $vacancyLongitude);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                array_push($response, array(
                    '1' => $vacancyId, // vacancy_id
                    '2' => $vacancyCreatedByName, // vacancy_created_by_name
                    '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                    '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                    '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                    '6' => $vacancyCircleColor, // $vacancyCircleColor

                    '7' => $vacancyTitle, // vacancy_title
                    '8' => $vacancyDescription, // vacancy_description
                    '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                    'a' => $vacancySubjectTitle, // vacancy_subject_title

                    'b' => $salaryTag, // $salaryTag
                    'c' => $expTag, // $expTag
                    'd' => $timeTag, // $timeTag

                    'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                    'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                    'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                    'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                    'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                    'j' => $distance, // distance

                    'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                    'l' => $vacancyDateCreated, // vacancy_date_created
                    'm' => $hasAppliedToTheVacancy,
                    'o' => $vacancyLocalAddress
                ));
            }
            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfParticularGuestSchoolVacancies($userId, $guestSchoolId)
    {
        $stream = new stream();
        $course = new course();
        $subject = new subject();
        $school = new school();

        $isDeleted = 0;
        $isClosed = 0;
        try {

            if ($school->getIsPrimeFromGuestSchoolId($guestSchoolId)) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $vacancyType = "prime_school";
                $queryListOfVacancies = "select vacancy_id, type, title, description, stream_id, course_id,
                course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum, exp_years_min,
                exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image, vacancy_image_link, 
                number_of_applicants, date_created, local_address
                from vacancy where is_deleted = $isDeleted and type = $vacancyType
                and is_closed = $isClosed;";
                $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
                $response = array();
                while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                    $vacancyId = intval($row['vacancy_id']);
                    $vacancySchoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                    if ($schoolId == $vacancySchoolId) {
                        $vacancyType = $row['type'];
                        $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                        $vacancyTitle = $row['title'];
                        $vacancyDescription = $row['description'];
                        $vacancyStreamId = intval($row['stream_id']);
                        $vacancyCourseId = intval($row['course_id']);
                        $vacancyCourseYearId = intval($row['course_year_id']);
                        $vacancySubjectId = intval($row['subject_id']);
                        $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                        $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                        $vacancyExpYearsMin = $row['exp_years_min'];
                        $vacancyExpYearsMax = $row['exp_years_max'];
                        $vacancyStartTime = $row['start_time'];
                        $vacancyEndTime = $row['end_time'];
                        $vacancyNumberOfHours = $row['number_of_hours'];
                        $vacancyHasImage = $row['vacancy_has_image'];
                        $vacancyImageLink = $row['vacancy_image_link'];
                        $vacancyLatitude = 0;
                        $vacancyLongitude = 0;
                        $vacancyNumberOfApplicants = $row['number_of_applicants'];
                        $vacancyDateCreated = getTimeAgo($row['date_created']);
                        $vacancyLocalAddress = $row['local_address'];

                        $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                        if ($hasAppliedToTheVacancy) {
                            $hasAppliedToTheVacancy = 1;
                        } else {
                            $hasAppliedToTheVacancy = 0;
                        }

                        $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                        $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                        $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                        $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $distance = "";

                        $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                        $vacancyStartTime = new DateTime($vacancyStartTime);
                        $vacancyStartTime = $vacancyStartTime->format('g:i a');

                        $vacancyEndTime = new DateTime($vacancyEndTime);
                        $vacancyEndTime = $vacancyEndTime->format('g:i a');

                        $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                        $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                        array_push($response, array(
                            '1' => $vacancyId, // vacancy_id
                            '2' => $vacancyCreatedByName, // vacancy_created_by_name
                            '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                            '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                            '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                            '6' => $vacancyCircleColor, // $vacancyCircleColor

                            '7' => $vacancyTitle, // vacancy_title
                            '8' => $vacancyDescription, // vacancy_description
                            '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                            'a' => $vacancySubjectTitle, // vacancy_subject_title

                            'b' => $salaryTag, // $salaryTag
                            'c' => $expTag, // $expTag
                            'd' => $timeTag, // $timeTag

                            'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                            'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                            'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                            'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                            'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                            'j' => $distance, // distance

                            'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                            'l' => $vacancyDateCreated, // vacancy_date_created
                            'm' => $hasAppliedToTheVacancy,
                            'o' => $vacancyLocalAddress
                        ));
                    }
                }
            } else {
                $vacancyType = "guest_school";
                $queryListOfVacancies = "select vacancy_id, type, title, description, stream_id, course_id,
                course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum, exp_years_min,
                exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image, vacancy_image_link, 
                number_of_applicants, date_created
                from vacancy where is_deleted = $isDeleted and type = $vacancyType and is_closed = $isClosed;";
                $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
                $response = array();
                while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                    $vacancyId = intval($row['vacancy_id']);
                    $vacancySchoolId = $this->getGuestSchoolIdFromVacancyId($vacancyId);
                    if ($guestSchoolId == $vacancySchoolId) {
                        $vacancyType = $row['type'];
                        $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                        $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                        $vacancyTitle = $row['title'];
                        $vacancyDescription = $row['description'];
                        $vacancyStreamId = intval($row['stream_id']);
                        $vacancyCourseId = intval($row['course_id']);
                        $vacancyCourseYearId = intval($row['course_year_id']);
                        $vacancySubjectId = intval($row['subject_id']);
                        $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                        $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                        $vacancyExpYearsMin = $row['exp_years_min'];
                        $vacancyExpYearsMax = $row['exp_years_max'];
                        $vacancyStartTime = $row['start_time'];
                        $vacancyEndTime = $row['end_time'];
                        $vacancyNumberOfHours = $row['number_of_hours'];
                        $vacancyHasImage = $row['vacancy_has_image'];
                        $vacancyImageLink = $row['vacancy_image_link'];
                        $vacancyLatitude = 0;
                        $vacancyLongitude = 0;
                        $vacancyNumberOfApplicants = $row['number_of_applicants'];
                        $vacancyDateCreated = getTimeAgo($row['date_created']);

                        $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                        if ($hasAppliedToTheVacancy) {
                            $hasAppliedToTheVacancy = 1;
                        } else {
                            $hasAppliedToTheVacancy = 0;
                        }

                        $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                        $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                        $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                        $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $distance = "";

                        $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                        $vacancyStartTime = new DateTime($vacancyStartTime);
                        $vacancyStartTime = $vacancyStartTime->format('g:i a');

                        $vacancyEndTime = new DateTime($vacancyEndTime);
                        $vacancyEndTime = $vacancyEndTime->format('g:i a');

                        $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                        $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                        array_push($response, array(
                            '1' => $vacancyId, // vacancy_id
                            '2' => $vacancyCreatedByName, // vacancy_created_by_name
                            '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                            '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                            '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                            '6' => $vacancyCircleColor, // $vacancyCircleColor

                            '7' => $vacancyTitle, // vacancy_title
                            '8' => $vacancyDescription, // vacancy_description
                            '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                            'a' => $vacancySubjectTitle, // vacancy_subject_title

                            'b' => $salaryTag, // $salaryTag
                            'c' => $expTag, // $expTag
                            'd' => $timeTag, // $timeTag

                            'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                            'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                            'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                            'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                            'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                            'j' => $distance, // distance

                            'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                            'l' => $vacancyDateCreated, // vacancy_date_created
                            'm' => $hasAppliedToTheVacancy
                        ));
                    }
                }
            }

            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfRelatedToMySubjectsNearestVacancies($userId, $userLat, $userLong)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;

        try {
            $queryListOfVacancies = "SELECT
              *, (
                6371 * acos (
                cos ( radians($userLat) )
                * cos( radians( vacancy_latitude ) )
                * cos( radians( vacancy_longitude ) - radians($userLong) )
                + sin ( radians($userLat) )
                * sin( radians( vacancy_latitude ) )
                )
                ) AS distance
                FROM vacancy
                HAVING distance < 50 AND is_deleted = $isDeleted
                AND is_closed = $isClosed ORDER BY distance asc
                LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancySubjectId = $row['subject_id'];
                $jobProfileId = $this->getJobProfileIdFromUserId($userId);
                if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                    $vacancyId = $row['vacancy_id'];
                    $vacancyType = $row['type'];
                    $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                    $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                    $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                    $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                    $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                    $vacancyTitle = $row['title'];
                    $vacancyDescription = $row['description'];
                    $vacancyStreamId = $row['stream_id'];
                    $vacancyCourseId = $row['course_id'];
                    $vacancyCourseYearId = $row['course_year_id'];
                    $vacancySubjectId = $row['subject_id'];
                    $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                    $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                    $vacancyExpYearsMin = $row['exp_years_min'];
                    $vacancyExpYearsMax = $row['exp_years_max'];
                    $vacancyStartTime = $row['start_time'];
                    $vacancyEndTime = $row['end_time'];
                    $vacancyNumberOfHours = $row['number_of_hours'];
                    $vacancyHasImage = $row['vacancy_has_image'];
                    $vacancyImageLink = $row['vacancy_image_link'];
                    $vacancyLatitude = $row['vacancy_latitude'];
                    $vacancyLongitude = $row['vacancy_longitude'];
                    $vacancyNumberOfApplicants = $row['number_of_applicants'];
                    $vacancyDateCreated = getTimeAgo($row['date_created']);
                    $vacancyLocalAddress = $row['local_address'];

                    $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                    if ($hasAppliedToTheVacancy) {
                        $hasAppliedToTheVacancy = 1;
                    } else {
                        $hasAppliedToTheVacancy = 0;
                    }

                    $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                    $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                    $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $distance = $general->distanceBetweenTwoPoints($userLat, $userLong, $vacancyLatitude, $vacancyLongitude);

                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    array_push($response, array(
                        '1' => $vacancyId, // vacancy_id
                        '2' => $vacancyCreatedByName, // vacancy_created_by_name
                        '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                        '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                        '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                        '6' => $vacancyCircleColor, // $vacancyCircleColor

                        '7' => $vacancyTitle, // vacancy_title
                        '8' => $vacancyDescription, // vacancy_description
                        '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                        'a' => $vacancySubjectTitle, // vacancy_subject_title

                        'b' => $salaryTag, // $salaryTag
                        'c' => $expTag, // $expTag
                        'd' => $timeTag, // $timeTag

                        'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                        'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                        'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                        'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                        'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                        'j' => $distance, // distance

                        'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                        'l' => $vacancyDateCreated, // vacancy_date_created
                        'm' => $hasAppliedToTheVacancy,
                        'o' => $vacancyLocalAddress
                    ));
                }
            }

            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubjectNearestVacancies($userId, $userLat, $userLong, $subjectId)
    {
        $general = new general();
        $stream = new stream();
        $course = new course();
        $subject = new subject();

        $isDeleted = 0;
        $isClosed = 0;

        try {
            $queryListOfVacancies = "SELECT
                *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( vacancy_latitude ) )
            * cos( radians( vacancy_longitude ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( vacancy_latitude ) )
            )
            ) AS distance
            FROM vacancy
            HAVING distance < 50 AND is_deleted = $isDeleted AND subject_id = $subjectId
            AND is_closed = $isClosed ORDER BY distance asc
            LIMIT 0 , 50;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyLocalAddress = $row['local_address'];

                $hasAppliedToTheVacancy = $this->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                if ($hasAppliedToTheVacancy) {
                    $hasAppliedToTheVacancy = 1;
                } else {
                    $hasAppliedToTheVacancy = 0;
                }

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $distance = $general->distanceBetweenTwoPoints($userLat, $userLong, $vacancyLatitude, $vacancyLongitude);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                array_push($response, array(
                    '1' => $vacancyId, // vacancy_id
                    '2' => $vacancyCreatedByName, // vacancy_created_by_name
                    '3' => $vacancyCreatedByAbb, // vacancy_created_by_abb
                    '4' => $vacancyCreatedByHasImage, // vacancy_created_by_has_image
                    '5' => $vacancyCreatedByImageLink, // vacancy_created_by_image_link
                    '6' => $vacancyCircleColor, // $vacancyCircleColor

                    '7' => $vacancyTitle, // vacancy_title
                    '8' => $vacancyDescription, // vacancy_description
                    '9' => $vacancyStreamCourseYearTag, // $vacancyStreamCourseYearTag
                    'a' => $vacancySubjectTitle, // vacancy_subject_title

                    'b' => $salaryTag, // $salaryTag
                    'c' => $expTag, // $expTag
                    'd' => $timeTag, // $timeTag

                    'e' => $vacancyNumberOfHours, // vacancy_number_of_hours
                    'f' => $vacancyHasImage, // vacancy_vacancy_has_image
                    'g' => $vacancyImageLink, // vacancy_vacancy_image_link
                    'h' => $vacancyLatitude, // vacancy_vacancy_latitude
                    'i' => $vacancyLongitude, // vacancy_vacancy_longitude

                    'j' => $distance, // distance

                    'k' => $vacancyNumberOfApplicants, // vacancy_number_of_applicants
                    'l' => $vacancyDateCreated, // vacancy_date_created
                    'm' => $hasAppliedToTheVacancy,
                    'o' => $vacancyLocalAddress
                ));
            }
            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPostVacancies($schoolId)
    {
        try {
            $user = new user();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfSchoolVacancies = "select vacancy_id from vacancy_prime_school where prime_school_id = $schoolId;";
            $resultListOfSchoolVacancies = mysqli_query($this->con, $queryListOfSchoolVacancies);
            $responseListOfSchoolVacancies = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {

                } else {
                    $vacancyCreatedByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                    $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);

                    if ($vacancyIsClosed > 0) {
                        $vacancyClosedByUserPrimeId = $this->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserAccountId = $this->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserSubAccountType = $this->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId, $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                    } else {
                        $vacancyClosedByName = "";
                    }

                    $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                    $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                    $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                    $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                    $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                    $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                    $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                    $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                    $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                    $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                    $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                    $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                    $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                    $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);

                    $vacancyDateCreated = getTimeAgo($this->getDateCreatedFromVacancyId($vacancyId));
                    $vacancyDateClosed = getTimeAgo($this->getDateClosedFromVacancyId($vacancyId));

                    array_push($responseListOfSchoolVacancies, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed
                    ));
                }
            }
            if (isset($responseListOfSchoolVacancies)) {
                return $responseListOfSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentPostVacancies($userAccountId)
    {
        try {
            $user = new user();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfPrimeStudentVacancies = "select vacancy_id from vacancy_prime_student where created_by_student_id = $userAccountId;";
            $resultListOfPrimeStudentVacancies = mysqli_query($this->con, $queryListOfPrimeStudentVacancies);
            $responseListOfPrimeStudentVacancies = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {

                } else {
                    $vacancyCreatedByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                    $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);

                    if ($vacancyIsClosed > 0) {
                        $vacancyClosedByUserPrimeId = $this->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserAccountId = $this->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserSubAccountType = $this->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId, $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                    } else {
                        $vacancyClosedByName = "";
                    }

                    $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                    $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                    $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                    $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                    $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                    $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                    $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                    $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                    $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                    $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                    $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                    $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                    $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                    $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);

                    $vacancyDateCreated = getTimeAgo($this->getDateCreatedFromVacancyId($vacancyId));
                    $vacancyDateClosed = getTimeAgo($this->getDateClosedFromVacancyId($vacancyId));

                    array_push($responseListOfPrimeStudentVacancies, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed
                    ));
                }
            }
            if (isset($responseListOfPrimeStudentVacancies)) {
                return $responseListOfPrimeStudentVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianVacancies($userAccountId)
    {
        try {
            $user = new user();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfPrimeGuardianVacancies = "select vacancy_id from vacancy_prime_guardian where created_by_guardian_id = $userAccountId;";
            $resultListOfPrimeGuardianVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianVacancies);
            $responseListOfPrimeGuardianVacancies = array();

            while ($row = mysqli_fetch_array($resultListOfPrimeGuardianVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {

                } else {
                    $vacancyCreatedByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                    $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);

                    if ($vacancyIsClosed > 0) {
                        $vacancyClosedByUserPrimeId = $this->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserAccountId = $this->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserSubAccountType = $this->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId, $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                    } else {
                        $vacancyClosedByName = "";
                    }

                    $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                    $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                    $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                    $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                    $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                    $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                    $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                    $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                    $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                    $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                    $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                    $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                    $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                    $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);

                    $vacancyDateCreated = getTimeAgo($this->getDateCreatedFromVacancyId($vacancyId));
                    $vacancyDateClosed = getTimeAgo($this->getDateClosedFromVacancyId($vacancyId));

                    array_push($responseListOfPrimeGuardianVacancies, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed
                    ));
                }
            }

            if (isset($responseListOfPrimeGuardianVacancies)) {
                return $responseListOfPrimeGuardianVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestSchoolPostVacancies()
    {
        try {
            $user = new user();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfGuestSchoolVacancies = "SELECT vacancy_id FROM vacancy_guest_school ORDER BY date_modified DESC;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $responseListOfGuestSchoolVacancies = array();
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {

                } else {
                    $vacancyCreatedByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                    $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);

                    if ($vacancyIsClosed > 0) {
                        $vacancyClosedByUserPrimeId = $this->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserAccountId = $this->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserSubAccountType = $this->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId, $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                    } else {
                        $vacancyClosedByName = "";
                    }

                    $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                    $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                    $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                    $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                    $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                    $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                    $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                    $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                    $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                    $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                    $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                    $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                    $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                    $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);

                    $vacancyDateCreated = getTimeAgo($this->getDateCreatedFromVacancyId($vacancyId));
                    $vacancyDateClosed = getTimeAgo($this->getDateClosedFromVacancyId($vacancyId));

                    array_push($responseListOfGuestSchoolVacancies, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed
                    ));
                }
            }
            if (isset($responseListOfGuestSchoolVacancies)) {
                return $responseListOfGuestSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestParentPostVacancies($userId)
    {
        try {
            $user = new user();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $queryListOfGuestSchoolVacancies = "select vacancy_id from vacancy_guest_parent where created_by_user_id = $userId;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $responseListOfGuestSchoolVacancies = array();
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {

                } else {
                    $vacancyCreatedByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyCreatedByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyCreatedByName = $user->getOfficialUserName($vacancyCreatedByUserPrimeId, $vacancyCreatedByUserAccountId, $vacancyCreatedByUserSubAccountType);
                    $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);

                    if ($vacancyIsClosed > 0) {
                        $vacancyClosedByUserPrimeId = $this->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserAccountId = $this->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                        $vacancyClosedByUserSubAccountType = $this->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                        $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId, $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                    } else {
                        $vacancyClosedByName = "";
                    }

                    $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                    $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                    $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                    $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                    $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                    $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                    $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                    $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                    $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                    $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                    $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                    $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                    $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                    $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                    $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                    $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                    $vacancyStartTime = new DateTime($vacancyStartTime);
                    $vacancyStartTime = $vacancyStartTime->format('g:i a');

                    $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                    $vacancyEndTime = new DateTime($vacancyEndTime);
                    $vacancyEndTime = $vacancyEndTime->format('g:i a');

                    $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                    $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                    $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                    $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                    $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);

                    $vacancyDateCreated = getTimeAgo($this->getDateCreatedFromVacancyId($vacancyId));
                    $vacancyDateClosed = getTimeAgo($this->getDateClosedFromVacancyId($vacancyId));

                    array_push($responseListOfGuestSchoolVacancies, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed
                    ));
                }
            }
            if (isset($responseListOfGuestSchoolVacancies)) {
                return $responseListOfGuestSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function listOfSchoolMessagesVacancies($userId, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();

            $queryListOfPrimeSchoolVacancies = "select vacancy_id from vacancy_prime_school where prime_school_id = $schoolId;";
            $resultListOfPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfPrimeSchoolVacancies);
            $response = array();

            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $queryListOfPrimeSchoolMessagesVacancies = "select vacancy_reply_id, vacancy_message_list_id, room, total_message_count, 
                last_message from vacancy_messages_list where vacancy_id = $vacancyId order by date_modified desc;";
                $resultListOfPrimeSchoolMessagesVacancies = mysqli_query($this->con, $queryListOfPrimeSchoolMessagesVacancies);

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /* Closed */
                        while ($row = mysqli_fetch_array($resultListOfPrimeSchoolMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $vacancy->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";

                            array_push($response, array(
                                '1' => $vacancyMessageListId,
                                '2' => $subjectTitle,
                                '3' => $vacancyMessageListRoom,
                                '4' => $vacancyMessageListLastMessage,
                                '5' => $vacancyMessageListCandidateUserName,
                                '6' => $vacancyMessageUserMessageUnReadCount,
                                '7' => $vacancyMessageListCandidateUserPic,
                                '8' => $vacancyMessageListCandidateUserOnline,
                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                'b' => $vacancyMessageUserMessageMuteByUser,
                                'c' => "closed",

                                'd' => $vacancyType,
                                'e' => $isClosed,
                                'f' => $vacancyDateCreated,
                                'g' => $vacancyHasImage,
                                'h' => $vacancyImageLink,
                                'i' => $vacancyMessageListCandidateUserId,
                                'j' => $candidateJobProfileId,
                                'k' => $candidateHasResume,
                                'l' => $candidateResumeLink,
                                'm' => $vacancyTitle,
                                'n' => $vacancyDescription,
                                'o' => $subjectExperience,
                                'p' => $candidateBio,
                                'q' => $schoolId,
                                'r' => $vacancyId

                            ));
                        }
                    } else {
                        /* Open vacancy  */
                        while ($row = mysqli_fetch_array($resultListOfPrimeSchoolMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $vacancy->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";

                            /* Replies - no action taken yet */
                            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                            ) {
                                array_push($response, array(
                                    '1' => $vacancyMessageListId,
                                    '2' => $subjectTitle,
                                    '3' => $vacancyMessageListRoom,
                                    '4' => $vacancyMessageListLastMessage,
                                    '5' => $vacancyMessageListCandidateUserName,
                                    '6' => $vacancyMessageUserMessageUnReadCount,
                                    '7' => $vacancyMessageListCandidateUserPic,
                                    '8' => $vacancyMessageListCandidateUserOnline,
                                    '9' => $vacancyMessageListCandidateUserLastSeen,
                                    'a' => $vacancyMessageListCandidateUserSubAccountType,
                                    'b' => $vacancyMessageUserMessageMuteByUser,
                                    'c' => "replies",

                                    'd' => $vacancyType,
                                    'e' => $isClosed,
                                    'f' => $vacancyDateCreated,
                                    'g' => $vacancyHasImage,
                                    'h' => $vacancyImageLink,
                                    'i' => $vacancyMessageListCandidateUserId,
                                    'j' => $candidateJobProfileId,
                                    'k' => $candidateHasResume,
                                    'l' => $candidateResumeLink,
                                    'm' => $vacancyTitle,
                                    'n' => $vacancyDescription,
                                    'o' => $subjectExperience,
                                    'p' => $candidateBio,
                                    'q' => $schoolId,
                                    'r' => $vacancyId
                                ));
                            } else {
                                if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0 and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1) {
                                    $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                                    if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                            /* Interview */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "interview",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        } else {
                                            /* Shortlisted */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "shortlisted",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentMessagesVacancies($userId, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();

            $queryListOfPrimeStudentVacancies = "select vacancy_id from vacancy_prime_student where created_by_student_id = $userAccountId;";
            $resultListOfPrimeStudentVacancies = mysqli_query($this->con, $queryListOfPrimeStudentVacancies);
            $response = array();

            while ($row = mysqli_fetch_array($resultListOfPrimeStudentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $queryListOfPrimeStudentMessagesVacancies = "select vacancy_reply_id, vacancy_message_list_id, room, total_message_count,
                last_message from vacancy_messages_list where vacancy_id = $vacancyId order by date_modified desc;";
                $resultListOfPrimeStudentMessagesVacancies = mysqli_query($this->con, $queryListOfPrimeStudentMessagesVacancies);

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /* Closed */
                        while ($row = mysqli_fetch_array($resultListOfPrimeStudentMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $vacancy->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";

                            array_push($response, array(
                                '1' => $vacancyMessageListId,
                                '2' => $subjectTitle,
                                '3' => $vacancyMessageListRoom,
                                '4' => $vacancyMessageListLastMessage,
                                '5' => $vacancyMessageListCandidateUserName,
                                '6' => $vacancyMessageUserMessageUnReadCount,
                                '7' => $vacancyMessageListCandidateUserPic,
                                '8' => $vacancyMessageListCandidateUserOnline,
                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                'b' => $vacancyMessageUserMessageMuteByUser,
                                'c' => "closed",

                                'd' => $vacancyType,
                                'e' => $isClosed,
                                'f' => $vacancyDateCreated,
                                'g' => $vacancyHasImage,
                                'h' => $vacancyImageLink,
                                'i' => $vacancyMessageListCandidateUserId,
                                'j' => $candidateJobProfileId,
                                'k' => $candidateHasResume,
                                'l' => $candidateResumeLink,
                                'm' => $vacancyTitle,
                                'n' => $vacancyDescription,
                                'o' => $subjectExperience,
                                'p' => $candidateBio,
                                'q' => $schoolId,
                                'r' => $vacancyId
                            ));
                        }
                    } else {
                        /* Open vacancy  */
                        while ($row = mysqli_fetch_array($resultListOfPrimeStudentMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $vacancy->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";

                            /* Replies - no action taken yet */
                            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                            ) {
                                array_push($response, array(
                                    '1' => $vacancyMessageListId,
                                    '2' => $subjectTitle,
                                    '3' => $vacancyMessageListRoom,
                                    '4' => $vacancyMessageListLastMessage,
                                    '5' => $vacancyMessageListCandidateUserName,
                                    '6' => $vacancyMessageUserMessageUnReadCount,
                                    '7' => $vacancyMessageListCandidateUserPic,
                                    '8' => $vacancyMessageListCandidateUserOnline,
                                    '9' => $vacancyMessageListCandidateUserLastSeen,
                                    'a' => $vacancyMessageListCandidateUserSubAccountType,
                                    'b' => $vacancyMessageUserMessageMuteByUser,
                                    'c' => "replies",

                                    'd' => $vacancyType,
                                    'e' => $isClosed,
                                    'f' => $vacancyDateCreated,
                                    'g' => $vacancyHasImage,
                                    'h' => $vacancyImageLink,
                                    'i' => $vacancyMessageListCandidateUserId,
                                    'j' => $candidateJobProfileId,
                                    'k' => $candidateHasResume,
                                    'l' => $candidateResumeLink,
                                    'm' => $vacancyTitle,
                                    'n' => $vacancyDescription,
                                    'o' => $subjectExperience,
                                    'p' => $candidateBio,
                                    'q' => $schoolId,
                                    'r' => $vacancyId
                                ));
                            } else {
                                if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0 and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1) {
                                    $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                                    if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                            /* Interview */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "interview",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        } else {
                                            /* Shortlisted */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "shortlisted",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianMessagesVacancies($userId, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();

            $queryListOfPrimeGuardianVacancies = "select vacancy_id from vacancy_prime_guardian where created_by_guardian_id = $userAccountId;";
            $resultListOfPrimeGuardianVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianVacancies);
            $response = array();

            while ($row = mysqli_fetch_array($resultListOfPrimeGuardianVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $queryListOfPrimeGuardianMessagesVacancies = "select vacancy_reply_id, vacancy_message_list_id, room, total_message_count, 
                last_message from vacancy_messages_list where vacancy_id = $vacancyId order by date_modified desc;";
                $resultListOfPrimeGuardianMessagesVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianMessagesVacancies);

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /* Closed */
                        while ($row = mysqli_fetch_array($resultListOfPrimeGuardianMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $vacancy->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";


                            array_push($response, array(
                                '1' => $vacancyMessageListId,
                                '2' => $subjectTitle,
                                '3' => $vacancyMessageListRoom,
                                '4' => $vacancyMessageListLastMessage,
                                '5' => $vacancyMessageListCandidateUserName,
                                '6' => $vacancyMessageUserMessageUnReadCount,
                                '7' => $vacancyMessageListCandidateUserPic,
                                '8' => $vacancyMessageListCandidateUserOnline,
                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                'b' => $vacancyMessageUserMessageMuteByUser,
                                'c' => "closed",

                                'd' => $vacancyType,
                                'e' => $isClosed,
                                'f' => $vacancyDateCreated,
                                'g' => $vacancyHasImage,
                                'h' => $vacancyImageLink,
                                'i' => $vacancyMessageListCandidateUserId,
                                'j' => $candidateJobProfileId,
                                'k' => $candidateHasResume,
                                'l' => $candidateResumeLink,
                                'm' => $vacancyTitle,
                                'n' => $vacancyDescription,
                                'o' => $subjectExperience,
                                'p' => $candidateBio,
                                'q' => $schoolId,
                                'r' => $vacancyId
                            ));
                        }
                    } else {
                        /* Open vacancy  */
                        while ($row = mysqli_fetch_array($resultListOfPrimeGuardianMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $this->getCandidateUserIdFromVacancyMessageListId($vacancyMessageListId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";

                            /* Replies - no action taken yet */
                            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                            ) {
                                array_push($response, array(
                                    '1' => $vacancyMessageListId,
                                    '2' => $subjectTitle,
                                    '3' => $vacancyMessageListRoom,
                                    '4' => $vacancyMessageListLastMessage,
                                    '5' => $vacancyMessageListCandidateUserName,
                                    '6' => $vacancyMessageUserMessageUnReadCount,
                                    '7' => $vacancyMessageListCandidateUserPic,
                                    '8' => $vacancyMessageListCandidateUserOnline,
                                    '9' => $vacancyMessageListCandidateUserLastSeen,
                                    'a' => $vacancyMessageListCandidateUserSubAccountType,
                                    'b' => $vacancyMessageUserMessageMuteByUser,
                                    'c' => "replies",

                                    'd' => $vacancyType,
                                    'e' => $isClosed,
                                    'f' => $vacancyDateCreated,
                                    'g' => $vacancyHasImage,
                                    'h' => $vacancyImageLink,
                                    'i' => $vacancyMessageListCandidateUserId,
                                    'j' => $candidateJobProfileId,
                                    'k' => $candidateHasResume,
                                    'l' => $candidateResumeLink,
                                    'm' => $vacancyTitle,
                                    'n' => $vacancyDescription,
                                    'o' => $subjectExperience,
                                    'p' => $candidateBio,
                                    'q' => $schoolId,
                                    'r' => $vacancyId
                                ));
                            } else {
                                if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0 and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1) {
                                    $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                                    if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                            /* Interview */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "interview",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        } else {
                                            /* Shortlisted */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "shortlisted",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $schoolId,
                                                'r' => $vacancyId
                                            ));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestParentMessagesVacancies($userId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();

            $queryListOfGuestParentVacancies = "select vacancy_id from vacancy_guest_parent where created_by_user_id = $userId;";
            $resultListOfGuestParentVacancies = mysqli_query($this->con, $queryListOfGuestParentVacancies);
            $response = array();

            while ($row = mysqli_fetch_array($resultListOfGuestParentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $queryListOfGuestParentMessagesVacancies = "select vacancy_reply_id, vacancy_message_list_id, room, total_message_count,
                last_message from vacancy_messages_list where vacancy_id = $vacancyId order by date_modified desc;";
                $resultListOfGuestParentMessagesVacancies = mysqli_query($this->con, $queryListOfGuestParentMessagesVacancies);

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /* Closed */
                        while ($row = mysqli_fetch_array($resultListOfGuestParentMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 0;
                            $userPrimeId = 0;
                            $userAccountId = 0;
                            $userSubAccountType = "";
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";


                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";
                            $vacancySchoolId = 0;

                            array_push($response, array(
                                '1' => $vacancyMessageListId,
                                '2' => $subjectTitle,
                                '3' => $vacancyMessageListRoom,
                                '4' => $vacancyMessageListLastMessage,
                                '5' => $vacancyMessageListCandidateUserName,
                                '6' => $vacancyMessageUserMessageUnReadCount,
                                '7' => $vacancyMessageListCandidateUserPic,
                                '8' => $vacancyMessageListCandidateUserOnline,
                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                'b' => $vacancyMessageUserMessageMuteByUser,
                                'c' => "closed",

                                'd' => $vacancyType,
                                'e' => $isClosed,
                                'f' => $vacancyDateCreated,
                                'g' => $vacancyHasImage,
                                'h' => $vacancyImageLink,
                                'i' => $vacancyMessageListCandidateUserId,
                                'j' => $candidateJobProfileId,
                                'k' => $candidateHasResume,
                                'l' => $candidateResumeLink,
                                'm' => $vacancyTitle,
                                'n' => $vacancyDescription,
                                'o' => $subjectExperience,
                                'p' => $candidateBio,
                                'q' => $vacancySchoolId,
                                'r' => $vacancyId
                            ));
                        }
                    } else {
                        /* Open vacancy  */
                        while ($row = mysqli_fetch_array($resultListOfGuestParentMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 0;
                            $userPrimeId = 0;
                            $userAccountId = 0;
                            $userSubAccountType = "";
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";
                            $vacancySchoolId = 0;

                            /* Replies - no action taken yet */
                            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                            ) {
                                array_push($response, array(
                                    '1' => $vacancyMessageListId,
                                    '2' => $subjectTitle,
                                    '3' => $vacancyMessageListRoom,
                                    '4' => $vacancyMessageListLastMessage,
                                    '5' => $vacancyMessageListCandidateUserName,
                                    '6' => $vacancyMessageUserMessageUnReadCount,
                                    '7' => $vacancyMessageListCandidateUserPic,
                                    '8' => $vacancyMessageListCandidateUserOnline,
                                    '9' => $vacancyMessageListCandidateUserLastSeen,
                                    'a' => $vacancyMessageListCandidateUserSubAccountType,
                                    'b' => $vacancyMessageUserMessageMuteByUser,
                                    'c' => "replies",

                                    'd' => $vacancyType,
                                    'e' => $isClosed,
                                    'f' => $vacancyDateCreated,
                                    'g' => $vacancyHasImage,
                                    'h' => $vacancyImageLink,
                                    'i' => $vacancyMessageListCandidateUserId,
                                    'j' => $candidateJobProfileId,
                                    'k' => $candidateHasResume,
                                    'l' => $candidateResumeLink,
                                    'm' => $vacancyTitle,
                                    'n' => $vacancyDescription,
                                    'o' => $subjectExperience,
                                    'p' => $candidateBio,
                                    'q' => $vacancySchoolId,
                                    'r' => $vacancyId
                                ));
                            } else {
                                if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0 and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1) {
                                    $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                                    if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                            /* Interview */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "interview",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $vacancySchoolId,
                                                'r' => $vacancyId
                                            ));
                                        } else {
                                            /* Shortlisted */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "shortlisted",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $vacancySchoolId,
                                                'r' => $vacancyId
                                            ));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestSchoolMessagesVacancies($userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();

            $queryListOfGuestSchoolVacancies = "SELECT vacancy_id FROM vacancy_guest_school ORDER BY date_modified DESC;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $response = array();

            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $queryListOfGuestSchoolMessagesVacancies = "select vacancy_reply_id, vacancy_message_list_id, room, total_message_count, last_message
                from vacancy_messages_list where vacancy_id = $vacancyId order by date_modified desc;";
                $resultListOfGuestSchoolMessagesVacancies = mysqli_query($this->con, $queryListOfGuestSchoolMessagesVacancies);

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        while ($row = mysqli_fetch_array($resultListOfGuestSchoolMessagesVacancies)) {

                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $this->getCandidateUserIdFromVacancyMessageListId($vacancyMessageListId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";
                            $vacancySchoolId = $vacancy->getGuestSchoolIdFromVacancyId($vacancyId);

                            array_push($response, array(
                                '1' => $vacancyMessageListId,
                                '2' => $subjectTitle,
                                '3' => $vacancyMessageListRoom,
                                '4' => $vacancyMessageListLastMessage,
                                '5' => $vacancyMessageListCandidateUserName,
                                '6' => $vacancyMessageUserMessageUnReadCount,
                                '7' => $vacancyMessageListCandidateUserPic,
                                '8' => $vacancyMessageListCandidateUserOnline,
                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                'b' => $vacancyMessageUserMessageMuteByUser,
                                'c' => "closed",

                                'd' => $vacancyType,
                                'e' => $isClosed,
                                'f' => $vacancyDateCreated,
                                'g' => $vacancyHasImage,
                                'h' => $vacancyImageLink,
                                'i' => $vacancyMessageListCandidateUserId,
                                'j' => $candidateJobProfileId,
                                'k' => $candidateHasResume,
                                'l' => $candidateResumeLink,
                                'm' => $vacancyTitle,
                                'n' => $vacancyDescription,
                                'o' => $subjectExperience,
                                'p' => $candidateBio,
                                'q' => $vacancySchoolId,
                                'r' => $vacancyId
                            ));
                        }
                    } else {
                        /* Open vacancy  */
                        while ($row = mysqli_fetch_array($resultListOfGuestSchoolMessagesVacancies)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $vacancyMessageListId = $row['vacancy_message_list_id'];
                            $vacancyMessageListRoom = $row['room'];
                            $vacancyMessageListTotalMessageCount = $row['total_message_count'];
                            $vacancyMessageListLastMessage = $row['last_message'];
                            $isCandidate = 0;
                            $isPrime = 1;
                            $vacancyMessageUserId = $this->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $vacancyMessageUserMessageReadCount = $this->getVacancyMessageUserMessageReadCount($vacancyMessageUserId);
                            $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;

                            $vacancyMessageUserMessageMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
                            $vacancyType = $vacancy->getVacancyTypeFromVacancyId($vacancyId);
                            $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);

                            $vacancyMessageListCandidateUserId = $this->getCandidateUserIdFromVacancyMessageListId($vacancyMessageListId);
                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($vacancyMessageListCandidateUserId);

                            $vacancyMessageListCandidateUserPic = $user->getUserPic($vacancyMessageListCandidateUserId);
                            $vacancyMessageListCandidateUserOnline = $user->isUserOnline($vacancyMessageListCandidateUserId);
                            if ($vacancyMessageListCandidateUserOnline) {
                                $vacancyMessageListCandidateUserOnline = 1;
                                $vacancyMessageListCandidateUserLastSeen = "Online";
                            } else {
                                $vacancyMessageListCandidateUserOnline = 0;
                                $vacancyMessageListCandidateUserLastSeen = getTimeAgo($user->getUserLastSeen($vacancyMessageListCandidateUserId));
                            }

                            $vacancyMessageListCandidateUserName = $user->getUserNameFromUserId($vacancyMessageUserId);
                            $vacancyMessageListCandidateUserSubAccountType = "Guest";

                            $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                            $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                            $vacancyHasImage = 0;
                            $vacancyImageLink = "";

                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            $subjectExperience = $vacancy->getCandidateSubjectTeachingExpYears($subjectId, $vacancyMessageListCandidateUserId);
                            $candidateBio = $vacancy->getCandidateBio($vacancyMessageListCandidateUserId);

                            $vacancyTitle = "";
                            $vacancyDescription = "";
                            $vacancySchoolId = $vacancy->getGuestSchoolIdFromVacancyId($vacancyId);

                            /* Replies - no action taken yet */
                            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                                $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                            ) {
                                array_push($response, array(
                                    '1' => $vacancyMessageListId,
                                    '2' => $subjectTitle,
                                    '3' => $vacancyMessageListRoom,
                                    '4' => $vacancyMessageListLastMessage,
                                    '5' => $vacancyMessageListCandidateUserName,
                                    '6' => $vacancyMessageUserMessageUnReadCount,
                                    '7' => $vacancyMessageListCandidateUserPic,
                                    '8' => $vacancyMessageListCandidateUserOnline,
                                    '9' => $vacancyMessageListCandidateUserLastSeen,
                                    'a' => $vacancyMessageListCandidateUserSubAccountType,
                                    'b' => $vacancyMessageUserMessageMuteByUser,
                                    'c' => "replies",

                                    'd' => $vacancyType,
                                    'e' => $isClosed,
                                    'f' => $vacancyDateCreated,
                                    'g' => $vacancyHasImage,
                                    'h' => $vacancyImageLink,
                                    'i' => $vacancyMessageListCandidateUserId,
                                    'j' => $candidateJobProfileId,
                                    'k' => $candidateHasResume,
                                    'l' => $candidateResumeLink,
                                    'm' => $vacancyTitle,
                                    'n' => $vacancyDescription,
                                    'o' => $subjectExperience,
                                    'p' => $candidateBio,
                                    'q' => $vacancySchoolId,
                                    'r' => $vacancyId
                                ));
                            } else {
                                if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0
                                    and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                                ) {
                                    $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                                    if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                            /* Interview */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "interview",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $vacancySchoolId,
                                                'r' => $vacancyId
                                            ));
                                        } else {
                                            /* Shortlisted */
                                            array_push($response, array(
                                                '1' => $vacancyMessageListId,
                                                '2' => $subjectTitle,
                                                '3' => $vacancyMessageListRoom,
                                                '4' => $vacancyMessageListLastMessage,
                                                '5' => $vacancyMessageListCandidateUserName,
                                                '6' => $vacancyMessageUserMessageUnReadCount,
                                                '7' => $vacancyMessageListCandidateUserPic,
                                                '8' => $vacancyMessageListCandidateUserOnline,
                                                '9' => $vacancyMessageListCandidateUserLastSeen,
                                                'a' => $vacancyMessageListCandidateUserSubAccountType,
                                                'b' => $vacancyMessageUserMessageMuteByUser,
                                                'c' => "shortlisted",

                                                'd' => $vacancyType,
                                                'e' => $isClosed,
                                                'f' => $vacancyDateCreated,
                                                'g' => $vacancyHasImage,
                                                'h' => $vacancyImageLink,
                                                'i' => $vacancyMessageListCandidateUserId,
                                                'j' => $candidateJobProfileId,
                                                'k' => $candidateHasResume,
                                                'l' => $candidateResumeLink,
                                                'm' => $vacancyTitle,
                                                'n' => $vacancyDescription,
                                                'o' => $subjectExperience,
                                                'p' => $candidateBio,
                                                'q' => $vacancySchoolId,
                                                'r' => $vacancyId
                                            ));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestSchoolRepliesVacancies()
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfGuestSchoolVacancies = "SELECT vacancy_id FROM vacancy_guest_school;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $responseListOfGuestSchoolRepliesVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 0;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfGuestSchoolRepliesVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfGuestSchoolRepliesVacancy = mysqli_query($this->con, $queryListOfGuestSchoolRepliesVacancy);

                        while ($row = mysqli_fetch_array($resultListOfGuestSchoolRepliesVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfGuestSchoolRepliesVacancy, array(
                                '1' => $vacancyReplyId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $candidateUserId,
                                'f' => $candidateJobProfileId,
                                'g' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfGuestSchoolRepliesVacancy)) {
                return $responseListOfGuestSchoolRepliesVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestParentRepliesVacancies($userId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfGuestParentVacancies = "select vacancy_id from vacancy_guest_parent where created_by_user_id = $userId;";
            $resultListOfGuestParentVacancies = mysqli_query($this->con, $queryListOfGuestParentVacancies);
            $responseListOfGuestParentRepliesVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfGuestParentVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 0;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfGuestParentRepliesVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected and is_shortlisted = $isShortlisted 
                        order by date_modified;";
                        $resultListOfGuestParentRepliesVacancy = mysqli_query($this->con, $queryListOfGuestParentRepliesVacancy);

                        while ($row = mysqli_fetch_array($resultListOfGuestParentRepliesVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfGuestParentRepliesVacancy, array(
                                '1' => $vacancyReplyId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $candidateUserId,
                                'f' => $candidateJobProfileId,
                                'g' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfGuestParentRepliesVacancy)) {
                return $responseListOfGuestParentRepliesVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolRepliesVacancies($schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeSchoolVacancies = "select vacancy_id from vacancy_prime_school where prime_school_id = $schoolId 
            order by date_modified desc;";
            $resultListOfPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfPrimeSchoolVacancies);
            $responseListOfPrimeSchoolRepliesVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {

                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 0;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeSchoolRepliesVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfPrimeSchoolRepliesVacancy = mysqli_query($this->con, $queryListOfPrimeSchoolRepliesVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeSchoolRepliesVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeSchoolRepliesVacancy, array(
                                '1' => $vacancyReplyId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $candidateUserId,
                                'f' => $candidateJobProfileId,
                                'g' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeSchoolRepliesVacancy)) {
                return $responseListOfPrimeSchoolRepliesVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentRepliesVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeStudentVacancies = "select vacancy_id from vacancy_prime_student where created_by_student_id = $userAccountId;";
            $resultListOfPrimeStudentVacancies = mysqli_query($this->con, $queryListOfPrimeStudentVacancies);
            $responseListOfPrimeStudentRepliesVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 0;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeStudentRepliesVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfPrimeStudentRepliesVacancy = mysqli_query($this->con, $queryListOfPrimeStudentRepliesVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeStudentRepliesVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeStudentRepliesVacancy, array(
                                '1' => $vacancyReplyId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $candidateUserId,
                                'f' => $candidateJobProfileId,
                                'g' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeStudentRepliesVacancy)) {
                return $responseListOfPrimeStudentRepliesVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianRepliesVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeGuardianVacancies = "select vacancy_id from vacancy_prime_guardian where created_by_guardian_id = $userAccountId;";
            $resultListOfPrimeGuardianVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianVacancies);
            $responseListOfPrimeGuardianRepliesVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardianVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 0;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeGuardianRepliesVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfPrimeGuardianRepliesVacancy = mysqli_query($this->con, $queryListOfPrimeGuardianRepliesVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeGuardianRepliesVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeGuardianRepliesVacancy, array(
                                '1' => $vacancyReplyId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $candidateUserId,
                                'f' => $candidateJobProfileId,
                                'g' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeGuardianRepliesVacancy)) {
                return $responseListOfPrimeGuardianRepliesVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestSchoolShortlistedVacancies()
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfGuestSchoolVacancies = "SELECT vacancy_id FROM vacancy_guest_school ORDER BY date_modified DESC;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $responseListOfGuestSchoolShortlistedVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 1;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfGuestSchoolShortlistedVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfGuestSchoolShortlistedVacancy = mysqli_query($this->con, $queryListOfGuestSchoolShortlistedVacancy);

                        while ($row = mysqli_fetch_array($resultListOfGuestSchoolShortlistedVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            $vacancyShortlistedIsInterview = $this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            if ($vacancyShortlistedIsInterview > 0) {
                                $date = new DateTime($vacancyShortlistedInterviewDate);
                                $time = new DateTime($vacancyShortlistedInterviewTime);

                                $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                                $interviewTime = $interviewDateTimeStamp->format('Y-m-d H:i:s');
                                $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                                $timeRightNow = getServerTimeComplete();
                                $timeRightNow = strtotime($timeRightNow);
                                $interviewTime = strtotime($interviewTime);
                                $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;
                            } else {
                                $interviewDateTimeStamp = "";
                                $interviewDateTimeMicroSecond = 0;
                            }

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfGuestSchoolShortlistedVacancy, array(
                                '1' => $vacancyShortlistedId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $vacancyShortlistedIsInterview,
                                'f' => $vacancyShortlistedInterviewDate,
                                'g' => $vacancyShortlistedInterviewTime,
                                'h' => $vacancyShortlistedInterviewNumber,
                                'i' => $vacancyShortlistedIsDecline,
                                'j' => $vacancyShortlistedIsApproved,
                                'k' => $interviewDateTimeStamp,
                                'l' => $interviewDateTimeMicroSecond,
                                'm' => $candidateUserId,
                                'n' => $candidateJobProfileId,
                                'o' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfGuestSchoolShortlistedVacancy)) {
                return $responseListOfGuestSchoolShortlistedVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestParentShortlistedVacancies($userId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfGuestParentVacancies = "select vacancy_id from vacancy_guest_parent where created_by_user_id = $userId;";
            $resultListOfGuestParentVacancies = mysqli_query($this->con, $queryListOfGuestParentVacancies);
            $responseListOfGuestParentShortlistedVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfGuestParentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 1;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfGuestParentShortlistedVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected 
                        and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfGuestParentShortlistedVacancy = mysqli_query($this->con, $queryListOfGuestParentShortlistedVacancy);

                        while ($row = mysqli_fetch_array($resultListOfGuestParentShortlistedVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            $vacancyShortlistedIsInterview = $this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            if ($vacancyShortlistedIsInterview > 0) {
                                $date = new DateTime($vacancyShortlistedInterviewDate);
                                $time = new DateTime($vacancyShortlistedInterviewTime);

                                $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                                $interviewTime = $interviewDateTimeStamp->format('Y-m-d H:i:s');
                                $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                                $timeRightNow = getServerTimeComplete();
                                $timeRightNow = strtotime($timeRightNow);
                                $interviewTime = strtotime($interviewTime);
                                $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;
                            } else {
                                $interviewDateTimeStamp = "";
                                $interviewDateTimeMicroSecond = 0;
                            }

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfGuestParentShortlistedVacancy, array(
                                '1' => $vacancyShortlistedId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $vacancyShortlistedIsInterview,
                                'f' => $vacancyShortlistedInterviewDate,
                                'g' => $vacancyShortlistedInterviewTime,
                                'h' => $vacancyShortlistedInterviewNumber,
                                'i' => $vacancyShortlistedIsDecline,
                                'j' => $vacancyShortlistedIsApproved,
                                'k' => $interviewDateTimeStamp,
                                'l' => $interviewDateTimeMicroSecond,
                                'm' => $candidateUserId,
                                'n' => $candidateJobProfileId,
                                'o' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfGuestParentShortlistedVacancy)) {
                return $responseListOfGuestParentShortlistedVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolShortlistedVacancies($schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeSchoolVacancies = "select vacancy_id from vacancy_prime_school 
            where prime_school_id = $schoolId order by date_modified desc;";
            $resultListOfPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfPrimeSchoolVacancies);
            $responseListOfPrimeSchoolShortlistedVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 1;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeSchoolShortlistedVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies 
                        where vacancy_id = $vacancyId and is_deleted = $isDeleted and is_rejected = $isRejected and is_shortlisted = $isShortlisted 
                        order by date_modified;";
                        $resultListOfPrimeSchoolShortlistedVacancy = mysqli_query($this->con, $queryListOfPrimeSchoolShortlistedVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeSchoolShortlistedVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            $vacancyShortlistedIsInterview = $this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            if ($vacancyShortlistedIsInterview > 0) {
                                $date = new DateTime($vacancyShortlistedInterviewDate);
                                $time = new DateTime($vacancyShortlistedInterviewTime);

                                $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                                $interviewTime = $interviewDateTimeStamp->format('Y-m-d H:i:s');
                                $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                                $timeRightNow = getServerTimeComplete();
                                $timeRightNow = strtotime($timeRightNow);
                                $interviewTime = strtotime($interviewTime);
                                $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;
                            } else {
                                $interviewDateTimeStamp = "";
                                $interviewDateTimeMicroSecond = 0;
                            }

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeSchoolShortlistedVacancy, array(
                                '1' => $vacancyShortlistedId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $vacancyShortlistedIsInterview,
                                'f' => $vacancyShortlistedInterviewDate,
                                'g' => $vacancyShortlistedInterviewTime,
                                'h' => $vacancyShortlistedInterviewNumber,
                                'i' => $vacancyShortlistedIsDecline,
                                'j' => $vacancyShortlistedIsApproved,
                                'k' => $interviewDateTimeStamp,
                                'l' => $interviewDateTimeMicroSecond,
                                'm' => $candidateUserId,
                                'n' => $candidateJobProfileId,
                                'o' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeSchoolShortlistedVacancy)) {
                return $responseListOfPrimeSchoolShortlistedVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentShortlistedVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeStudentVacancies = "select vacancy_id from vacancy_prime_student where created_by_student_id = $userAccountId;";
            $resultListOfPrimeStudentVacancies = mysqli_query($this->con, $queryListOfPrimeStudentVacancies);
            $responseListOfPrimeStudentShortlistedVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 1;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeStudentShortlistedVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies where vacancy_id = $vacancyId 
                        and is_deleted = $isDeleted and is_rejected = $isRejected and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfPrimeStudentShortlistedVacancy = mysqli_query($this->con, $queryListOfPrimeStudentShortlistedVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeStudentShortlistedVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            $vacancyShortlistedIsInterview = $this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            if ($vacancyShortlistedIsInterview > 0) {
                                $date = new DateTime($vacancyShortlistedInterviewDate);
                                $time = new DateTime($vacancyShortlistedInterviewTime);

                                $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                                $interviewTime = $interviewDateTimeStamp->format('Y-m-d H:i:s');
                                $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                                $timeRightNow = getServerTimeComplete();
                                $timeRightNow = strtotime($timeRightNow);
                                $interviewTime = strtotime($interviewTime);
                                $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;
                            } else {
                                $interviewDateTimeStamp = "";
                                $interviewDateTimeMicroSecond = 0;
                            }

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeStudentShortlistedVacancy, array(
                                '1' => $vacancyShortlistedId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $vacancyShortlistedIsInterview,
                                'f' => $vacancyShortlistedInterviewDate,
                                'g' => $vacancyShortlistedInterviewTime,
                                'h' => $vacancyShortlistedInterviewNumber,
                                'i' => $vacancyShortlistedIsDecline,
                                'j' => $vacancyShortlistedIsApproved,
                                'k' => $interviewDateTimeStamp,
                                'l' => $interviewDateTimeMicroSecond,
                                'm' => $candidateUserId,
                                'n' => $candidateJobProfileId,
                                'o' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeStudentShortlistedVacancy)) {
                return $responseListOfPrimeStudentShortlistedVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianShortlistedVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $vacancy = new vacancy();
            $queryListOfPrimeGuardianVacancies = "select vacancy_id from vacancy_prime_guardian where created_by_guardian_id = $userAccountId;";
            $resultListOfPrimeGuardianVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianVacancies);
            $responseListOfPrimeGuardianShortlistedVacancy = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardianVacancies)) {
                $vacancyId = $row['vacancy_id'];
                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                        /*Do nothing*/
                    } else {
                        $isDeleted = 0;
                        $isRejected = 0;
                        $isShortlisted = 1;
                        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                        $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                        $queryListOfPrimeGuardianShortlistedVacancy = "select vacancy_reply_id, candidate_user_id from vacancy_replies where vacancy_id = $vacancyId 
                        and is_deleted = $isDeleted and is_rejected = $isRejected and is_shortlisted = $isShortlisted order by date_modified;";
                        $resultListOfPrimeGuardianShortlistedVacancy = mysqli_query($this->con, $queryListOfPrimeGuardianShortlistedVacancy);

                        while ($row = mysqli_fetch_array($resultListOfPrimeGuardianShortlistedVacancy)) {
                            $vacancyReplyId = $row['vacancy_reply_id'];
                            $candidateUserId = $row['candidate_user_id'];
                            $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                            $candidateHighestQualification = $this->getCandidateHighestQualification($candidateUserId);
                            $candidateUserPic = $user->getUserPic($candidateUserId);
                            $candidateTeachingExpYears = $this->getCandidateTeachingExpYears($candidateUserId);
                            $candidateSubjectExpYears = $this->getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId);
                            $candidateLastJob = $this->getCandidateLastJob($candidateUserId);
                            $candidateDateOfBirth = $this->getCandidateDateOfBirth($candidateUserId);
                            $candidateAge = $this->getCandidateAge($candidateUserId);
                            $candidateBio = $this->getCandidateBio($candidateUserId);
                            $candidateHasReviews = $this->getCandidateHasReviews($candidateUserId, $vacancySubjectId);
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            $vacancyShortlistedIsInterview = $this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedIsApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);

                            $candidateDateOfBirth = new DateTime($candidateDateOfBirth);
                            $candidateDateOfBirth = $candidateDateOfBirth->format('jS F Y, l');

                            if ($vacancyShortlistedIsInterview > 0) {
                                $date = new DateTime($vacancyShortlistedInterviewDate);
                                $time = new DateTime($vacancyShortlistedInterviewTime);

                                $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                                $interviewTime = $interviewDateTimeStamp->format('Y-m-d H:i:s');
                                $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                                $timeRightNow = getServerTimeComplete();
                                $timeRightNow = strtotime($timeRightNow);
                                $interviewTime = strtotime($interviewTime);
                                $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;
                            } else {
                                $interviewDateTimeStamp = "";
                                $interviewDateTimeMicroSecond = 0;
                            }

                            $candidateJobProfileId = $vacancy->getJobProfileIdFromUserId($candidateUserId);
                            $candidateHasResume = $vacancy->getHasResumeFromJobProfileId($candidateJobProfileId);
                            if ($candidateHasResume > 0) {
                                $candidateResumeLink = $vacancy->getResumeLinkFromJobProfileId($candidateJobProfileId);
                            } else {
                                $candidateResumeLink = "";
                            }

                            array_push($responseListOfPrimeGuardianShortlistedVacancy, array(
                                '1' => $vacancyShortlistedId,
                                '2' => $vacancySubjectTitle,
                                '3' => $candidateUserName,
                                '4' => $candidateUserPic,
                                '5' => $candidateLastJob,
                                '6' => $candidateTeachingExpYears,
                                '7' => $candidateHighestQualification,
                                '8' => $candidateDateOfBirth,
                                '9' => $candidateAge,
                                'a' => $candidateBio,
                                'b' => $candidateResumeLink,
                                'c' => $candidateSubjectExpYears,
                                'd' => $candidateHasReviews,
                                'e' => $vacancyShortlistedIsInterview,
                                'f' => $vacancyShortlistedInterviewDate,
                                'g' => $vacancyShortlistedInterviewTime,
                                'h' => $vacancyShortlistedInterviewNumber,
                                'i' => $vacancyShortlistedIsDecline,
                                'j' => $vacancyShortlistedIsApproved,
                                'k' => $interviewDateTimeStamp,
                                'l' => $interviewDateTimeMicroSecond,
                                'm' => $candidateUserId,
                                'n' => $candidateJobProfileId,
                                'o' => $candidateHasResume
                            ));
                        }
                    }
                }
            }
            if (isset($responseListOfPrimeGuardianShortlistedVacancy)) {
                return $responseListOfPrimeGuardianShortlistedVacancy;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function messageChatVacancy($vacancyMessageListId, $messageFirebaseId, $message, $messageType, $userId, $isPrime,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCandidate = 0;
        /*Check if user exist*/
        if ($this->userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->createVacancyChatMessage($vacancyMessageListId, $vacancyMessageUserId, $messageFirebaseId, $message, $messageType,
                $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createVacancyMessageUser($vacancyMessageListId, $isCandidate, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($this->createVacancyChatMessage($vacancyMessageListId, $vacancyMessageUserId, $messageFirebaseId, $message, $messageType,
                    $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function muteChatVacancy($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCandidate = 0;
        if ($this->userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
            $isMuteByUser = $this->getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId);
            if ($isMuteByUser > 0) {
                $isMuteByUser = 0;
                if ($this->setMuteByUserFromVacancyMessageUserId($vacancyMessageUserId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromVacancyMessageUserId($vacancyMessageUserId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            if ($this->createVacancyMessageUser($vacancyMessageListId, $isCandidate, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromVacancyMessageUserId($vacancyMessageUserId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function listOfAllPrimeSchoolVacancies($isDeleted)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $vacancyType = "prime_school";

            $responseListOfVacancies = array();
            $queryListOfVacancies = "select vacancy_id, title, description, stream_id,
            course_id, course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum,
            exp_years_min, exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image,
            vacancy_image_link, number_of_applicants, date_created, is_closed, date_closed
            from vacancy where is_deleted = $isDeleted and type = '$vacancyType' 
            order by date_modified desc limit 100;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = getTimeAgo($row['date_closed']);

                if ($vacancyIsClosed > 0) {
                    $vacancyClosedByUserPrimeId = $vacancy->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserAccountId = $vacancy->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId,
                        $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                } else {
                    $vacancyClosedByName = "";
                }

                $vacancyCreatedByName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);

                array_push($responseListOfVacancies, array(
                    '1' => $vacancyId,
                    '2' => $vacancyCreatedByName,
                    '3' => $vacancyCreatedByAbb,
                    '4' => $vacancyCreatedByHasImage,
                    '5' => $vacancyCreatedByImageLink,
                    '6' => $vacancyCircleColor,

                    '7' => $vacancyTitle,
                    '8' => $vacancyDescription,
                    '9' => $vacancyStreamCourseYearTag,
                    'a' => $vacancySubjectTitle,

                    'b' => $salaryTag,
                    'c' => $expTag,
                    'd' => $timeTag,

                    'e' => $vacancyNumberOfHours,
                    'f' => $vacancyHasImage,
                    'g' => $vacancyImageLink,
                    'h' => $vacancyNumberOfApplicants,
                    'i' => $vacancyDateCreated,

                    'j' => $vacancyIsClosed,

                    'k' => $vacancyClosedByName,
                    'l' => $vacancyDateClosed
                ));
            }
            if (isset($responseListOfVacancies)) {
                return $responseListOfVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function listOfAllPrimeGuardianVacancies($isDeleted)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $vacancyType = "prime_guardian";

            $responseListOfVacancies = array();
            $queryListOfVacancies = "select vacancy_id, title, description, stream_id,
            course_id, course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum,
            exp_years_min, exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image,
            vacancy_image_link, number_of_applicants, date_created, is_closed, date_closed
            from vacancy where is_deleted = $isDeleted and type = '$vacancyType' 
            order by date_modified desc limit 100;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = getTimeAgo($row['date_closed']);

                if ($vacancyIsClosed > 0) {
                    $vacancyClosedByUserPrimeId = $vacancy->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserAccountId = $vacancy->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId,
                        $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                } else {
                    $vacancyClosedByName = "";
                }

                $vacancyCreatedByName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);

                array_push($responseListOfVacancies, array(
                    '1' => $vacancyId,
                    '2' => $vacancyCreatedByName,
                    '3' => $vacancyCreatedByAbb,
                    '4' => $vacancyCreatedByHasImage,
                    '5' => $vacancyCreatedByImageLink,
                    '6' => $vacancyCircleColor,

                    '7' => $vacancyTitle,
                    '8' => $vacancyDescription,
                    '9' => $vacancyStreamCourseYearTag,
                    'a' => $vacancySubjectTitle,

                    'b' => $salaryTag,
                    'c' => $expTag,
                    'd' => $timeTag,

                    'e' => $vacancyNumberOfHours,
                    'f' => $vacancyHasImage,
                    'g' => $vacancyImageLink,
                    'h' => $vacancyNumberOfApplicants,
                    'i' => $vacancyDateCreated,

                    'j' => $vacancyIsClosed,

                    'k' => $vacancyClosedByName,
                    'l' => $vacancyDateClosed
                ));
            }
            if (isset($responseListOfVacancies)) {
                return $responseListOfVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllPrimeStudentVacancies($isDeleted)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $vacancyType = "prime_student";

            $responseListOfVacancies = array();
            $queryListOfVacancies = "select vacancy_id, title, description, stream_id,
            course_id, course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum,
            exp_years_min, exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image,
            vacancy_image_link, number_of_applicants, date_created, is_closed, date_closed
            from vacancy where is_deleted = $isDeleted and type = '$vacancyType' 
            order by date_modified desc limit 100;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = getTimeAgo($row['date_closed']);

                if ($vacancyIsClosed > 0) {
                    $vacancyClosedByUserPrimeId = $vacancy->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserAccountId = $vacancy->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId,
                        $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                } else {
                    $vacancyClosedByName = "";
                }

                $vacancyCreatedByName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);

                array_push($responseListOfVacancies, array(
                    '1' => $vacancyId,
                    '2' => $vacancyCreatedByName,
                    '3' => $vacancyCreatedByAbb,
                    '4' => $vacancyCreatedByHasImage,
                    '5' => $vacancyCreatedByImageLink,
                    '6' => $vacancyCircleColor,

                    '7' => $vacancyTitle,
                    '8' => $vacancyDescription,
                    '9' => $vacancyStreamCourseYearTag,
                    'a' => $vacancySubjectTitle,

                    'b' => $salaryTag,
                    'c' => $expTag,
                    'd' => $timeTag,

                    'e' => $vacancyNumberOfHours,
                    'f' => $vacancyHasImage,
                    'g' => $vacancyImageLink,
                    'h' => $vacancyNumberOfApplicants,
                    'i' => $vacancyDateCreated,

                    'j' => $vacancyIsClosed,

                    'k' => $vacancyClosedByName,
                    'l' => $vacancyDateClosed
                ));
            }
            if (isset($responseListOfVacancies)) {
                return $responseListOfVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllGuestSchoolVacancies($isDeleted)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $vacancyType = "guest_school";

            $responseListOfVacancies = array();
            $queryListOfVacancies = "select vacancy_id, title, description, stream_id,
            course_id, course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum,
            exp_years_min, exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image,
            vacancy_image_link, number_of_applicants, date_created, is_closed, date_closed
            from vacancy where is_deleted = $isDeleted and type = '$vacancyType' 
            order by date_modified desc limit 100;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = getTimeAgo($row['date_closed']);

                if ($vacancyIsClosed > 0) {
                    $vacancyClosedByUserPrimeId = $vacancy->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserAccountId = $vacancy->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId,
                        $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                } else {
                    $vacancyClosedByName = "";
                }

                $vacancyCreatedByName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);

                array_push($responseListOfVacancies, array(
                    '1' => $vacancyId,
                    '2' => $vacancyCreatedByName,
                    '3' => $vacancyCreatedByAbb,
                    '4' => $vacancyCreatedByHasImage,
                    '5' => $vacancyCreatedByImageLink,
                    '6' => $vacancyCircleColor,

                    '7' => $vacancyTitle,
                    '8' => $vacancyDescription,
                    '9' => $vacancyStreamCourseYearTag,
                    'a' => $vacancySubjectTitle,

                    'b' => $salaryTag,
                    'c' => $expTag,
                    'd' => $timeTag,

                    'e' => $vacancyNumberOfHours,
                    'f' => $vacancyHasImage,
                    'g' => $vacancyImageLink,
                    'h' => $vacancyNumberOfApplicants,
                    'i' => $vacancyDateCreated,

                    'j' => $vacancyIsClosed,

                    'k' => $vacancyClosedByName,
                    'l' => $vacancyDateClosed
                ));
            }
            if (isset($responseListOfVacancies)) {
                return $responseListOfVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllGuestParentVacancies($isDeleted)
    {
        try {
            $user = new user();
            $vacancy = new vacancy();
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $vacancyType = "guest_parent";

            $responseListOfVacancies = array();
            $queryListOfVacancies = "select vacancy_id, title, description, stream_id,
            course_id, course_year_id, subject_id, salary_per_lecture_minimum, salary_per_lecture_maximum,
            exp_years_min, exp_years_max, start_time, end_time, number_of_hours, vacancy_has_image,
            vacancy_image_link, number_of_applicants, date_created, is_closed, date_closed
            from vacancy where is_deleted = $isDeleted and type = '$vacancyType' 
            order by date_modified desc limit 100;";
            $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
            while ($row = mysqli_fetch_array($resultListOfVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];
                $vacancyStreamId = $row['stream_id'];
                $vacancyCourseId = $row['course_id'];
                $vacancyCourseYearId = $row['course_year_id'];
                $vacancySubjectId = $row['subject_id'];
                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = getTimeAgo($row['date_created']);
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = getTimeAgo($row['date_closed']);

                if ($vacancyIsClosed > 0) {
                    $vacancyClosedByUserPrimeId = $vacancy->getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserAccountId = $vacancy->getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId);
                    $vacancyClosedByUserSubAccountType = $vacancy->getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId);
                    $vacancyClosedByName = $user->getOfficialUserName($vacancyClosedByUserPrimeId,
                        $vacancyClosedByUserAccountId, $vacancyClosedByUserSubAccountType);
                } else {
                    $vacancyClosedByName = "";
                }

                $vacancyCreatedByName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyStreamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $vacancyCourseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $vacancyCourseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $vacancyStreamTitle . " - " . $vacancyCourseTitle
                    . " - " . $vacancyCourseYearTitle;

                $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to "
                    . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);

                array_push($responseListOfVacancies, array(
                    '1' => $vacancyId,
                    '2' => $vacancyCreatedByName,
                    '3' => $vacancyCreatedByAbb,
                    '4' => $vacancyCreatedByHasImage,
                    '5' => $vacancyCreatedByImageLink,
                    '6' => $vacancyCircleColor,

                    '7' => $vacancyTitle,
                    '8' => $vacancyDescription,
                    '9' => $vacancyStreamCourseYearTag,
                    'a' => $vacancySubjectTitle,

                    'b' => $salaryTag,
                    'c' => $expTag,
                    'd' => $timeTag,

                    'e' => $vacancyNumberOfHours,
                    'f' => $vacancyHasImage,
                    'g' => $vacancyImageLink,
                    'h' => $vacancyNumberOfApplicants,
                    'i' => $vacancyDateCreated,

                    'j' => $vacancyIsClosed,

                    'k' => $vacancyClosedByName,
                    'l' => $vacancyDateClosed
                ));
            }
            if (isset($responseListOfVacancies)) {
                return $responseListOfVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createPrimeStudentVacancy($vacancyType, $vacancyTitle, $vacancyDescription,
                                              $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId,
                                              $vacancySubjectId, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                              $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                              $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                              $vacancyImageLink, $vacancyLongitude, $vacancyLatitude, $schoolId,
                                              $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy (type,title,description,stream_id,course_id,course_year_id,subject_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,vacancy_has_image,vacancy_image_link,
            vacancy_latitude,vacancy_longitude,is_deleted,is_closed,number_of_applicants,
            date_created,date_modified,date_closed) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $isDeleted = 0;
            $numberOfApplicants = 0;

            $stmt->bind_param("sssiiiiiiiissiisddiiisss", $vacancyType, $vacancyTitle, $vacancyDescription,
                $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId, $vacancySubjectId,
                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum,
                $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage, $vacancyImageLink,
                $vacancyLatitude, $vacancyLongitude, $isDeleted, $isClosed, $numberOfApplicants,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $vacancyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO vacancy_prime_student (vacancy_id,created_by_student_id) VALUES (?,?);");
                $stmt->bind_param("ii", $vacancyId, $userAccountId);
                $stmt->execute();
                $stmt->close();
                $this->notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                    $vacancyCourseYearId, $vacancySubjectId,
                    $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                    $vacancyStartTime, $vacancyEndTime, $vacancyLatitude,
                    $vacancyLongitude, $schoolId, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function createPrimeGuardianVacancy($vacancyType, $vacancyTitle, $vacancyDescription,
                                               $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId,
                                               $vacancySubjectId, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                               $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                               $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                               $vacancyImageLink, $vacancyLongitude, $vacancyLatitude,
                                               $schoolId, $userId, $userPrimeId, $userAccountId,
                                               $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy (type,title,description,stream_id,course_id,course_year_id,subject_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,vacancy_has_image,vacancy_image_link,
            vacancy_latitude,vacancy_longitude,is_deleted,is_closed,number_of_applicants,
            date_created,date_modified,date_closed) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $isDeleted = 0;
            $numberOfApplicants = 0;

            $stmt->bind_param("sssiiiiiiiissiisddiiisss", $vacancyType, $vacancyTitle, $vacancyDescription, $vacancyStreamId, $vacancyCourseId, $vacancyCourseYearId, $vacancySubjectId,
                $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime,
                $vacancyNumberOfHours, $vacancyHasImage, $vacancyImageLink,
                $vacancyLatitude, $vacancyLongitude, $isDeleted, $isClosed, $numberOfApplicants,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $vacancyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO vacancy_prime_guardian (vacancy_id,created_by_guardian_id) VALUES (?,?);");
                $stmt->bind_param("ii", $vacancyId, $userAccountId);
                $stmt->execute();
                $stmt->close();
                $this->notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                    $vacancyCourseYearId, $vacancySubjectId,
                    $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                    $vacancyStartTime, $vacancyEndTime, $vacancyLatitude,
                    $vacancyLongitude, $schoolId, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function updatePrimeStudentVacancy($vacancyId, $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum,
                                              $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum,
                                              $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                              $vacancyImageLink, $isDeleted)
    {
        if ($isDeleted > 0) {
            if ($this->setIsDeletedFromVacancyId($vacancyId, $isDeleted)) {
                $this->notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle);
                return true;
            } else {
                return false;
            }
        } else {
            try {
                $stmt = $this->con->prepare("UPDATE vacancy SET title = ?, description=?, salary_per_lecture_minimum=?,
                salary_per_lecture_maximum=?,exp_years_min=?,exp_years_max=?,start_time=?,end_time=?,number_of_hours=?,
                vacancy_has_image=?,vacancy_image_link=?,date_modified=? WHERE vacancy_id= ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("ssiiiissiissi", $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours,
                    $vacancyHasImage, $vacancyImageLink, $dateModified, $vacancyId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                        $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                        $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                        $vacancyEndTime, $vacancyNumberOfHours);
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
    }

    public function updatePrimeGuardianVacancy($vacancyId, $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum,
                                               $vacancySalaryPerLectureMaximum, $vacancyExpMinimum, $vacancyExpMaximum,
                                               $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours, $vacancyHasImage,
                                               $vacancyImageLink, $isDeleted)
    {
        if ($isDeleted > 0) {
            if ($this->setIsDeletedFromVacancyId($vacancyId, $isDeleted)) {
                $this->notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle);
                return true;
            } else {
                return false;
            }
        } else {
            try {
                $stmt = $this->con->prepare("UPDATE vacancy SET title=?, description=?, salary_per_lecture_minimum=?,
                salary_per_lecture_maximum=?,exp_years_min=?,exp_years_max=?,start_time=?,end_time=?,number_of_hours=?,
                vacancy_has_image=?,vacancy_image_link=?,date_modified=? WHERE vacancy_id= ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("ssiiiissiissi", $vacancyTitle, $vacancyDescription, $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                    $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime, $vacancyEndTime, $vacancyNumberOfHours,
                    $vacancyHasImage, $vacancyImageLink, $dateModified, $vacancyId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                        $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                        $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                        $vacancyEndTime, $vacancyNumberOfHours);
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
    }

    private function getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId)
    {
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $primeSchoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $schoolTitle = $school->getPrimeSchoolTitle($primeSchoolId);
                $createdBy = "School - " . $schoolTitle;
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $student = new student();
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $createdBy = "Aya user student - " . $studentName;
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                $guardian = new guardian();
                $user = new user();
                $guardianPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                $guardianName = $user->getCompleteUserNameFromUserPrimeId($guardianPrimeId);
                $createdBy = "Aya user parent - " . $guardianName;
            }
                break;

            case "guest_school": {
                $guestSchoolId = $this->getGuestSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $createdBy = "Aayaa team on behalf of - " . $guestSchoolTitle;
            }
                break;

            case "guest_parent": {
                $userId = $this->getUserIdFromVacancyId($vacancyId);
                $user = new user();
                $userName = $user->getUserNameFromUserId($userId);
                $createdBy = "Guest user - " . $userName;
            }
                break;

            default: {
                $userId = $this->getUserIdFromVacancyId($vacancyId);
                $user = new user();
                $userName = $user->getUserNameFromUserId($userId);
                $createdBy = "Guest user - " . $userName;
            }
                break;
        }
        return $createdBy;
    }

    private function getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId)
    {
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $primeSchoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByHasImage = $school->getPrimeSchoolHasImage($primeSchoolId);
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $student = new student();
                $createdByHasImage = $student->getStudentHasImageFromStudentId($studentId);
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                $guardian = new guardian();
                $user = new user();
                $guardianPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                $createdByHasImage = $user->getMainHasImageFromMainId($guardianPrimeId);
            }
                break;

            case "guest_school": {
                $guestSchoolId = $this->getGuestSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
            }
                break;

            case "guest_parent": {
                $createdByHasImage = 1;
            }
                break;

            default: {
                $createdByHasImage = 1;
            }
                break;
        }
        return $createdByHasImage;
    }

    private function getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId)
    {
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $primeSchoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByImageLink = $school->getPrimeSchoolImage($primeSchoolId);
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $student = new student();
                $createdByImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                $guardian = new guardian();
                $user = new user();
                $guardianPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                $createdByImageLink = $user->getMainImageLinkFromMainId($guardianPrimeId);
            }
                break;

            case "guest_school": {
                $guestSchoolId = $this->getGuestSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByImageLink = $school->getGuestSchoolImage($guestSchoolId);
            }
                break;

            case "guest_parent": {
                $userId = $this->getUserIdFromVacancyId($vacancyId);
                $user = new user();
                $createdByImageLink = $user->getGoogleProfilePicFromUserId($userId);
            }
                break;

            default: {
                $userId = $this->getUserIdFromVacancyId($vacancyId);
                $user = new user();
                $createdByImageLink = $user->getGoogleProfilePicFromUserId($userId);
            }
                break;
        }
        return $createdByImageLink;
    }

    private function getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId)
    {
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $primeSchoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByAbb = $school->getPrimeSchoolAbb($primeSchoolId);
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $student = new student();
                $createdByAbb = $student->getStudentAbbFromStudentId($studentId);
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                $guardian = new guardian();
                $user = new user();
                $guardianPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                $createdByAbb = $user->getMainAbbFromMainId($guardianPrimeId);
            }
                break;

            case "guest_school": {
                $guestSchoolId = $this->getGuestSchoolIdFromVacancyId($vacancyId);
                $school = new school();
                $createdByAbb = $school->getGuestSchoolAbb($guestSchoolId);
            }
                break;

            case "guest_parent": {
                $createdByAbb = "NA";
            }
                break;

            default: {
                $createdByAbb = "NA";
            }
                break;
        }
        return $createdByAbb;
    }

    private function getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId)
    {
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $userSubAccountType = "SchoolAdmin";
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $student = new student();
                $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                $guardian = new guardian();
                $userSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianId);
            }
                break;

            case "guest_school": {
                $userSubAccountType = "Main";
            }
                break;

            case "guest_parent": {
                $userSubAccountType = "Guest";
            }
                break;

            default: {
                $userSubAccountType = "Guest";
            }
                break;
        }
        return $userSubAccountType;
    }

    private function getPrimeSchoolIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_id FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeSchoolId);
                $stmt->fetch();
                $stmt->close();
                return $primeSchoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuestSchoolIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id FROM vacancy_guest_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getStudentIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_student_id FROM vacancy_prime_student WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuardianIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_guardian_id FROM vacancy_prime_guardian WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianId);
                $stmt->fetch();
                $stmt->close();
                return $guardianId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_id FROM vacancy_guest_parent WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    public function listOfMyVacancyApplications($userId)
    {
        try {
            $stream = new stream();
            $course = new course();
            $subject = new subject();

            $isDeleted = 0;
            $queryListOfMyVacancyApplications = "select vacancy_reply_id, vacancy_id, date_created from vacancy_replies where candidate_user_id = $userId 
            and is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfMyVacancyApplications = mysqli_query($this->con, $queryListOfMyVacancyApplications);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfMyVacancyApplications)) {
                $vacancyReplyId = $row['vacancy_reply_id'];
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyClosedByName = "";

                $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
                $vacancyDescription = $this->getDescriptionFromVacancyId($vacancyId);
                $vacancyStreamId = $this->getStreamIdFromVacancyId($vacancyId);
                $streamTitle = $stream->getStreamTitleFromStreamId($vacancyStreamId);

                $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
                $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

                $vacancyStreamCourseYearTag = $streamTitle . " - " . $courseTitle . " - " . $courseYearTitle;

                $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $this->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                $vacancySalaryPerLectureMaximum = $this->getSalaryPerLectureMaximumFromVacancyId($vacancyId);

                $vacancySalaryPerLectureMinimum = $vacancySalaryPerLectureMinimum + 0;
                $vacancySalaryPerLectureMaximum = $vacancySalaryPerLectureMaximum + 0;

                $salaryTag = $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";

                $vacancyExpYearsMin = $this->getExpYearsMinFromVacancyId($vacancyId);
                $vacancyExpYearsMax = $this->getExpYearsMaxFromVacancyId($vacancyId);
                $expTag = $vacancyExpYearsMin . " to " . $vacancyExpYearsMax . " years";

                $vacancyStartTime = $this->getStartTimeFromVacancyId($vacancyId);
                $vacancyStartTime = new DateTime($vacancyStartTime);
                $vacancyStartTime = $vacancyStartTime->format('g:i a');

                $vacancyEndTime = $this->getEndTimeFromVacancyId($vacancyId);
                $vacancyEndTime = new DateTime($vacancyEndTime);
                $vacancyEndTime = $vacancyEndTime->format('g:i a');

                $timeTag = $vacancyStartTime . " to " . $vacancyEndTime;

                $vacancyNumberOfHours = $this->getNumberOfHoursFromVacancyId($vacancyId);

                $vacancyHasImage = $this->getVacancyHasImageFromVacancyId($vacancyId);
                $vacancyImageLink = $this->getVacancyImageLinkFromVacancyId($vacancyId);

                $vacancyNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);
                $vacancyDateCreated = getTimeAgo($row['date_created']);

                $vacancyIsClosed = $this->getIsClosedFromVacancyId($vacancyId);
                if ($vacancyIsClosed > 0) {
                    $vacancyDateClosed = $this->getDateClosedFromVacancyId($vacancyId);
                } else {
                    $vacancyDateClosed = "";
                }
                /* Closed */
                if ($vacancyIsClosed > 0) {
                    $isRejected = 0;
                    $isDecline = 0;
                    $vacancyShortlistedInterviewNumber = 0;
                    $interviewDateTimeStamp = "";
                    $interviewDateTimeMicroSecond = 0;
                    if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0) {
                        $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                        if ($this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                            $isApproved = 1;
                        } else {
                            $isApproved = 0;
                        }
                    } else {
                        $isApproved = 0;
                    }
                    array_push($response, array(
                        '1' => $vacancyId,
                        '2' => $vacancyTitle,
                        '3' => $vacancyHasImage,
                        '4' => $vacancyImageLink,
                        '5' => $expTag,
                        '6' => $vacancyNumberOfApplicants,
                        '7' => $salaryTag,
                        '8' => $vacancyDescription,
                        '9' => $subjectName,
                        'a' => $vacancyStreamCourseYearTag,
                        'b' => $timeTag,
                        'c' => $vacancyNumberOfHours,
                        'd' => $vacancyDateCreated,
                        'e' => $vacancyCreatedByName,
                        'f' => $vacancyIsClosed,
                        'g' => $vacancyClosedByName,
                        'h' => $vacancyDateClosed,

                        'i' => $isApproved,
                        'j' => $isRejected,
                        'k' => $isDecline,
                        'l' => $vacancyShortlistedInterviewNumber,
                        'm' => $interviewDateTimeStamp,
                        'n' => $interviewDateTimeMicroSecond,
                        'o' => "closed"
                    ));
                } else {
                    /* Replies */
                    if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1) {
                        $isApproved = 0;
                        $isDecline = 0;
                        $isRejected = $row['is_rejected'];
                        $vacancyShortlistedInterviewNumber = 0;
                        $interviewDateTimeStamp = "";
                        $interviewDateTimeMicroSecond = 0;
                        $vacancyDateClosed = "";

                        array_push($response, array(
                            '1' => $vacancyId,
                            '2' => $vacancyTitle,
                            '3' => $vacancyHasImage,
                            '4' => $vacancyImageLink,
                            '5' => $expTag,
                            '6' => $vacancyNumberOfApplicants,
                            '7' => $salaryTag,
                            '8' => $vacancyDescription,
                            '9' => $subjectName,
                            'a' => $vacancyStreamCourseYearTag,
                            'b' => $timeTag,
                            'c' => $vacancyNumberOfHours,
                            'd' => $vacancyDateCreated,
                            'e' => $vacancyCreatedByName,
                            'f' => $vacancyIsClosed,
                            'g' => $vacancyClosedByName,
                            'h' => $vacancyDateClosed,

                            'i' => $isApproved,
                            'j' => $isRejected,
                            'k' => $isDecline,
                            'l' => $vacancyShortlistedInterviewNumber,
                            'm' => $interviewDateTimeStamp,
                            'n' => $interviewDateTimeMicroSecond,
                            'o' => "replies"
                        ));
                    } else {
                        $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                        if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                            $vacancyShortlistedInterviewDate = $this->getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewTime = $this->getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);
                            $date = new DateTime($vacancyShortlistedInterviewDate);
                            $time = new DateTime($vacancyShortlistedInterviewTime);

                            $interviewDateTimeStamp = new DateTime($date->format('Y-m-d') . ' ' . $time->format('H:i:s'));
                            $interviewTime = $interviewDateTimeStamp;
                            $interviewDateTimeStamp = $interviewDateTimeStamp->format('g i a, jS F Y');

                            $timeRightNow = getServerTimeComplete();
                            $timeRightNow = strtotime($timeRightNow);
                            $interviewTime = strtotime($interviewTime);
                            $interviewDateTimeMicroSecond = ($interviewTime - $timeRightNow) * 1000;

                            $isApproved = 0;
                            $isRejected = 0;
                            $isDecline = 0;

                            /* Interview */
                            array_push($response, array(
                                '1' => $vacancyId,
                                '2' => $vacancyTitle,
                                '3' => $vacancyHasImage,
                                '4' => $vacancyImageLink,
                                '5' => $expTag,
                                '6' => $vacancyNumberOfApplicants,
                                '7' => $salaryTag,
                                '8' => $vacancyDescription,
                                '9' => $subjectName,
                                'a' => $vacancyStreamCourseYearTag,
                                'b' => $timeTag,
                                'c' => $vacancyNumberOfHours,
                                'd' => $vacancyDateCreated,
                                'e' => $vacancyCreatedByName,
                                'f' => $vacancyIsClosed,
                                'g' => $vacancyClosedByName,
                                'h' => $vacancyDateClosed,

                                'i' => $isApproved,
                                'j' => $isRejected,
                                'k' => $isDecline,
                                'l' => $vacancyShortlistedInterviewNumber,
                                'm' => $interviewDateTimeStamp,
                                'n' => $interviewDateTimeMicroSecond,
                                'o' => "interview"
                            ));
                        } else {
                            /* Shortlisted */
                            $isApproved = $this->getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId);
                            $isRejected = $this->getIsRejectedFromVacancyReplyId($vacancyShortlistedId);
                            $isDecline = $this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId);
                            $vacancyShortlistedInterviewNumber = $this->getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);
                            $interviewDateTimeStamp = "";
                            $interviewDateTimeMicroSecond = 0;

                            array_push($response, array(
                                '1' => $vacancyId,
                                '2' => $vacancyTitle,
                                '3' => $vacancyHasImage,
                                '4' => $vacancyImageLink,
                                '5' => $expTag,
                                '6' => $vacancyNumberOfApplicants,
                                '7' => $salaryTag,
                                '8' => $vacancyDescription,
                                '9' => $subjectName,
                                'a' => $vacancyStreamCourseYearTag,
                                'b' => $timeTag,
                                'c' => $vacancyNumberOfHours,
                                'd' => $vacancyDateCreated,
                                'e' => $vacancyCreatedByName,
                                'f' => $vacancyIsClosed,
                                'g' => $vacancyClosedByName,
                                'h' => $vacancyDateClosed,

                                'i' => $isApproved,
                                'j' => $isRejected,
                                'k' => $isDecline,
                                'l' => $vacancyShortlistedInterviewNumber,
                                'm' => $interviewDateTimeStamp,
                                'n' => $interviewDateTimeMicroSecond,
                                'o' => "shortlisted"
                            ));
                        }
                    }
                }
            }

            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyVacancyMessages($userId)
    {
        try {
            $subject = new subject();
            $vacancy = new vacancy();
            $user = new user();

            $isCandidate = 1;
            $queryListOfMyVacancyMessageUserId = "select vacancy_message_list_id, message_read_count, mute_by_user from vacancy_message_users 
            where user_id = $userId and is_candidate = $isCandidate;";
            $resultListOfMyVacancyMessageUserId = mysqli_query($this->con, $queryListOfMyVacancyMessageUserId);
            $response = array();
            while ($row = mysqli_fetch_array($resultListOfMyVacancyMessageUserId)) {
                $vacancyMessageListId = $row['vacancy_message_list_id'];
                $vacancyMessageUserMessageReadCount = $row['message_read_count'];
                $vacancyMessageUserMessageMuteByUser = $row['mute_by_user'];

                $vacancyMessageListRoom = $this->getRoomFromVacancyMessageListId($vacancyMessageListId);
                $vacancyMessageListTotalMessageCount = $this->getTotalMessageCountFromVacancyMessageListId($vacancyMessageListId);
                $vacancyMessageUserMessageUnReadCount = $vacancyMessageListTotalMessageCount - $vacancyMessageUserMessageReadCount;
                $vacancyMessageListLastMessage = $vacancy->getLastMessageFromVacancyMessageListId($vacancyMessageListId);

                $vacancyId = $this->getVacancyIdFromVacancyMessageListId($vacancyMessageListId);

                $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $vacancyReplyId = $this->getVacancyReplyIdFromVacancyMessageListId($vacancyMessageListId);

                $vacancyCreatorPic = $this->getVacancyCreatorPic($vacancyId);
                $vacancyCircleColor = $this->getVacancyCircleColor($vacancyId);
                $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);

                $vacancyCreatorUserName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $vacancyTitle = $vacancy->getTitleFromVacancyId($vacancyId);
                $vacancyDescription = $vacancy->getDescriptionFromVacancyId($vacancyId);
                $vacancyDateCreated = $vacancy->getDateCreatedFromVacancyId($vacancyId);
                $vacancyDateCreated = getTimeAgo($vacancyDateCreated);
                $isClosed = $vacancy->getIsClosedFromVacancyId($vacancyId);
                $vacancyHasImage = $vacancy->getVacancyHasImageFromVacancyId($vacancyId);
                if ($vacancyHasImage > 0) {
                    $vacancyImageLink = $vacancy->getVacancyImageLinkFromVacancyId($vacancyId);
                } else {
                    $vacancyImageLink = "";
                }

                $vacancyMessageListCandidateUserId = 0;
                $candidateJobProfileId = 0;
                $candidateHasResume = 0;
                $candidateResumeLink = "";
                $subjectExperience = 0;
                $candidateBio = "";

                switch ($vacancyType) {
                    case "prime_school": {
                        $vacancySchoolId = $vacancy->getPrimeSchoolIdFromVacancyId($vacancyId);
                    }
                        break;

                    case "prime_student": {
                        $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                        $student = new student();
                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $vacancySchoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
                    }
                        break;

                    case "prime_guardian": {
                        $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);
                        $guardian = new guardian();
                        $guardianUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                        $vacancySchoolId = $user->getSchoolIdFromUserPrimeId($guardianUserPrimeId);
                    }
                        break;

                    case "guest_school": {
                        $vacancySchoolId = $vacancy->getGuestSchoolIdFromVacancyId($vacancyId);
                    }
                        break;

                    case "guest_parent": {
                        $vacancySchoolId = 0;
                    }
                        break;

                    default: {
                        $vacancySchoolId = 0;
                    }
                        break;
                }

                /* Closed */
                if ($this->getIsClosedFromVacancyId($vacancyId) > 0) {
                    array_push($response, array(
                        '1' => $vacancyMessageListId,
                        '2' => $subjectTitle,
                        '3' => $vacancyMessageListRoom,
                        '4' => $vacancyMessageListLastMessage,
                        '5' => $vacancyCreatorUserName,
                        '6' => $vacancyMessageUserMessageUnReadCount,
                        '7' => $vacancyCreatorPic,
                        '8' => 1,
                        '9' => "",
                        'a' => $vacancyCircleColor,
                        'b' => $vacancyMessageUserMessageMuteByUser,
                        'c' => "closed",

                        'd' => $vacancyType,
                        'e' => $isClosed,
                        'f' => $vacancyDateCreated,
                        'g' => $vacancyHasImage,
                        'h' => $vacancyImageLink,
                        'i' => $vacancyMessageListCandidateUserId,
                        'j' => $candidateJobProfileId,
                        'k' => $candidateHasResume,
                        'l' => $candidateResumeLink,
                        'm' => $vacancyTitle,
                        'n' => $vacancyDescription,
                        'o' => $subjectExperience,
                        'p' => $candidateBio,
                        'q' => $vacancySchoolId,
                        'r' => $vacancyId
                    ));
                } else {
                    /* Replies - no action taken yet */
                    if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) < 1 and
                        $this->getIsRejectedFromVacancyReplyId($vacancyReplyId) < 1 and
                        $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                    ) {
                        array_push($response, array(
                            '1' => $vacancyMessageListId,
                            '2' => $subjectTitle,
                            '3' => $vacancyMessageListRoom,
                            '4' => $vacancyMessageListLastMessage,
                            '5' => $vacancyCreatorUserName,
                            '6' => $vacancyMessageUserMessageUnReadCount,
                            '7' => $vacancyCreatorPic,
                            '8' => 1,
                            '9' => "",
                            'a' => $vacancyCircleColor,
                            'b' => $vacancyMessageUserMessageMuteByUser,
                            'c' => "replies",

                            'd' => $vacancyType,
                            'e' => $isClosed,
                            'f' => $vacancyDateCreated,
                            'g' => $vacancyHasImage,
                            'h' => $vacancyImageLink,
                            'i' => $vacancyMessageListCandidateUserId,
                            'j' => $candidateJobProfileId,
                            'k' => $candidateHasResume,
                            'l' => $candidateResumeLink,
                            'm' => $vacancyTitle,
                            'n' => $vacancyDescription,
                            'o' => $subjectExperience,
                            'p' => $candidateBio,
                            'q' => $vacancySchoolId,
                            'r' => $vacancyId

                        ));
                    } else {
                        if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0
                            and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                        ) {
                            $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
                            if ($this->getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId) < 1) {
                                if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                                    /* Interview */
                                    if ($this->getInterviewNumberFromVacancyReplyId($vacancyReplyId) > 0
                                        and $this->getIsDeletedFromVacancyReplyId($vacancyReplyId) < 1
                                    ) {
                                        array_push($response, array(
                                            '1' => $vacancyMessageListId,
                                            '2' => $subjectTitle,
                                            '3' => $vacancyMessageListRoom,
                                            '4' => $vacancyMessageListLastMessage,
                                            '5' => $vacancyCreatorUserName,
                                            '6' => $vacancyMessageUserMessageUnReadCount,
                                            '7' => $vacancyCreatorPic,
                                            '8' => 1,
                                            '9' => "",
                                            'a' => $vacancyCircleColor,
                                            'b' => $vacancyMessageUserMessageMuteByUser,
                                            'c' => "interview",

                                            'd' => $vacancyType,
                                            'e' => $isClosed,
                                            'f' => $vacancyDateCreated,
                                            'g' => $vacancyHasImage,
                                            'h' => $vacancyImageLink,
                                            'i' => $vacancyMessageListCandidateUserId,
                                            'j' => $candidateJobProfileId,
                                            'k' => $candidateHasResume,
                                            'l' => $candidateResumeLink,
                                            'm' => $vacancyTitle,
                                            'n' => $vacancyDescription,
                                            'o' => $subjectExperience,
                                            'p' => $candidateBio,
                                            'q' => $vacancySchoolId,
                                            'r' => $vacancyId
                                        ));
                                    }
                                } else {
                                    /* Shortlisted */
                                    array_push($response, array(
                                        '1' => $vacancyMessageListId,
                                        '2' => $subjectTitle,
                                        '3' => $vacancyMessageListRoom,
                                        '4' => $vacancyMessageListLastMessage,
                                        '5' => $vacancyCreatorUserName,
                                        '6' => $vacancyMessageUserMessageUnReadCount,
                                        '7' => $vacancyCreatorPic,
                                        '8' => 1,
                                        '9' => "",
                                        'a' => $vacancyCircleColor,
                                        'b' => $vacancyMessageUserMessageMuteByUser,
                                        'c' => "shortlisted",

                                        'd' => $vacancyType,
                                        'e' => $isClosed,
                                        'f' => $vacancyDateCreated,
                                        'g' => $vacancyHasImage,
                                        'h' => $vacancyImageLink,
                                        'i' => $vacancyMessageListCandidateUserId,
                                        'j' => $candidateJobProfileId,
                                        'k' => $candidateHasResume,
                                        'l' => $candidateResumeLink,
                                        'm' => $vacancyTitle,
                                        'n' => $vacancyDescription,
                                        'o' => $subjectExperience,
                                        'p' => $candidateBio,
                                        'q' => $vacancySchoolId,
                                        'r' => $vacancyId
                                    ));
                                }
                            }
                        }
                    }
                }
            }

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function rejectCandidate($vacancyReplyId)
    {
        if ($this->getIsDeletedFromVacancyReplyId($vacancyReplyId) > 0) {
            return false;
        } else {
            if ($this->getIsRejectedFromVacancyReplyId($vacancyReplyId) > 0) {
                $isRejected = 0;
                if ($this->setIsRejectedFromVacancyReplyId($isRejected, $vacancyReplyId)) {
                    $this->notifyCandidateOfReconsideration($vacancyReplyId);
                    return true;
                } else {
                    return false;
                }
            } else {
                $isRejected = 1;
                if ($this->setIsRejectedFromVacancyReplyId($isRejected, $vacancyReplyId)) {
                    $this->notifyCandidateOfRejection($vacancyReplyId);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public function setIsRejectedFromVacancyReplyId($isRejected, $vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_replies SET is_rejected = ?,date_modified = ? 
            WHERE vacancy_replies.vacancy_reply_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isRejected, $dateModified, $vacancyReplyId);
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

    public function setIsShortlistedFromVacancyReplyId($isShortlisted, $vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_replies SET is_shortlisted = ?,date_modified = ? 
            WHERE vacancy_replies.vacancy_reply_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isShortlisted, $dateModified, $vacancyReplyId);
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

    public function getJobProfileIdFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT job_profile_id FROM job_profile WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $stmt->bind_result($jobProfileId);
                $stmt->fetch();
                $stmt->close();
                return $jobProfileId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCandidateUserIdFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT candidate_user_id FROM vacancy_replies WHERE vacancy_reply_id = ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($candidateUserId);
                $stmt->fetch();
                $stmt->close();
                return $candidateUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestTeacherSubjectIdFromSubjectIdAndJobProfileId($subjectId, $jobProfileId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_teacher_subject_id FROM guest_teacher_subjects 
            WHERE subject_id = ? AND job_profile_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $jobProfileId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($guestTeacherSubjectId);
                $stmt->fetch();
                $stmt->close();
                return $guestTeacherSubjectId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfSubjectExistsNonDeletedInJobProfileUserDetails($subjectId, $jobProfileId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guest_teacher_subject_id FROM guest_teacher_subjects 
            WHERE subject_id = ? AND job_profile_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $jobProfileId, $isDeleted);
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

    public function getIsRejectedFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_rejected FROM vacancy_replies WHERE vacancy_reply_id= ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isRejected);
                $stmt->fetch();
                $stmt->close();
                return $isRejected;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsShortlistedFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_shortlisted FROM vacancy_replies WHERE vacancy_reply_id= ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isShortlisted);
                $stmt->fetch();
                $stmt->close();
                return $isShortlisted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM vacancy_replies WHERE vacancy_reply_id= ?;");
            $stmt->bind_param("i", $vacancyReplyId);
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

    public function getIsDeclineFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_decline FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDecline);
                $stmt->fetch();
                $stmt->close();
                return $isDecline;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsApprovedFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_approved FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isApproved);
                $stmt->fetch();
                $stmt->close();
                return $isApproved;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM vacancy_shortlisted WHERE vacancy_shortlisted_id = ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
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

    public function getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_interview FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isInterview);
                $stmt->fetch();
                $stmt->close();
                return $isInterview;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getInterviewDateFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT interview_date FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($interviewDate);
                $stmt->fetch();
                $stmt->close();
                return $interviewDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getInterviewTimeFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT interview_time FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($interviewTime);
                $stmt->fetch();
                $stmt->close();
                return $interviewTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getInterviewReminderNotificationFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT interview_reminder_notification FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($interviewReminderNotification);
                $stmt->fetch();
                $stmt->close();
                return $interviewReminderNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPostInterviewNotificationNotificationFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT post_interview_notification FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($postInterviewNotification);
                $stmt->fetch();
                $stmt->close();
                return $postInterviewNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_number = (interview_number + 1),date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $vacancyShortlistedId);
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

    private function removeInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_number = (interview_number - 1),date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $vacancyShortlistedId);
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

    public function getInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT interview_number FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($interviewNumber);
                $stmt->fetch();
                $stmt->close();
                return $interviewNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromVacancyReplyId($isDeleted, $vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_replies SET is_deleted = ?,date_modified = ? 
            WHERE vacancy_replies.vacancy_reply_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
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

    public function setIsDeclineFromVacancyShortlistedId($isDeleted, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET is_deleted = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDecline);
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

    public function setIsApprovedFromVacancyShortlistedId($isApproved, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET is_approved = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isApproved, $dateModified, $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isApproved);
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

    public function setIsDeletedFromVacancyShortlistedId($isDeleted, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET is_deleted = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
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

    public function setIsInterviewFromVacancyShortlistedId($isInterview, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET is_interview = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isInterview, $dateModified, $vacancyShortlistedId);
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

    public function setInterviewDateFromVacancyShortlistedId($interviewDate, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_date = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $interviewDate, $dateModified, $vacancyShortlistedId);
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

    public function setInterviewTimeFromVacancyShortlistedId($interviewTime, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_time = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $interviewTime, $dateModified, $vacancyShortlistedId);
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

    public function setInterviewReminderNotificationFromVacancyShortlistedId($interviewReminderNotification, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_reminder_notification = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $interviewReminderNotification, $dateModified, $vacancyShortlistedId);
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

    public function setPostInterviewNotificationNotificationFromVacancyShortlistedId($postInterviewNotification, $vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET post_interview_notification = ?,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $postInterviewNotification, $dateModified, $vacancyShortlistedId);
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

    public function setIsLiveFromGuestTeacherReviewId($isLive, $guestTeacherReviewId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_teacher_reviews SET is_live = ?,date_modified = ? 
            WHERE guest_teacher_reviews.guest_teacher_review_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $guestTeacherReviewId);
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

    public function setInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_shortlisted SET interview_number = interview_number + 1,date_modified = ? 
            WHERE vacancy_shortlisted.vacancy_shortlisted_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $vacancyShortlistedId);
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

    public function shortlistCandidate($vacancyReplyId)
    {
        if ($this->getIsDeletedFromVacancyReplyId($vacancyReplyId) > 0) {
            return false;
        } else {
            if ($this->getIsShortlistedFromVacancyReplyId($vacancyReplyId) > 0) {
                $isShortlisted = 0;
                if ($this->setIsShortlistedFromVacancyReplyId($isShortlisted, $vacancyReplyId)) {
                    $this->notifyCandidateOfShortlistRemoval($vacancyReplyId);
                    return true;
                } else {
                    return false;
                }
            } else {
                if ($this->userExistsVacancyShortlisted($vacancyReplyId)) {
                    $isShortlisted = 1;
                    if ($this->setIsShortlistedFromVacancyReplyId($isShortlisted, $vacancyReplyId)) {
                        $this->notifyCandidateOfShortlisted($vacancyReplyId);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    if ($this->createShortlistedCandidateEntry($vacancyReplyId)) {
                        $isShortlisted = 1;
                        if ($this->setIsShortlistedFromVacancyReplyId($isShortlisted, $vacancyReplyId)) {
                            $this->notifyCandidateOfShortlisted($vacancyReplyId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public function viewCandidateReviews($candidateUserId, $vacancyId)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $reviewLeft = 1;
            $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
            $jobProfileId = $this->getJobProfileIdFromUserId($candidateUserId);
            $guestTeacherSubjectId = $this->getGuestTeacherSubjectIdFromSubjectIdAndJobProfileId($subjectId, $jobProfileId, $isDeleted);
            $queryListOfCandidateReviews = "select * from guest_teacher_reviews where guest_teacher_subject_id = $guestTeacherSubjectId 
            and is_deleted=$isDeleted and is_live=$isLive and review_left=$reviewLeft order by date_modified desc;";
            $resultListOfCandidateReviews = mysqli_query($this->con, $queryListOfCandidateReviews);
            $responseListOfCandidateReviews = array();
            while ($row = mysqli_fetch_array($resultListOfCandidateReviews)) {
                $guestTeacherReviewId = $row['guest_teacher_review_id'];
                $reviewVacancyId = $row['vacancy_id'];
                $reviewVacancyType = $this->getVacancyTypeFromVacancyId($reviewVacancyId);
                $guestTeacherReviewDate = getTimeAgo($row['date_modified']);
                $guestTeacherReviewTitle = $row['title'];
                $guestTeacherReviewDescription = $row['description'];
                $guestTeacherReviewLeftByUserName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewLeftByUserHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewUserImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewUserAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);

                array_push($responseListOfCandidateReviews, array(
                    'guest_teacher_review_id' => $guestTeacherReviewId,
                    'guest_teacher_review_title' => $guestTeacherReviewTitle,
                    'guest_teacher_review_description' => $guestTeacherReviewDescription,
                    'guest_teacher_review_left_by_user_name' => $guestTeacherReviewLeftByUserName,
                    'guest_teacher_review_left_by_user_has_image' => $guestTeacherReviewLeftByUserHasImage,
                    'guest_teacher_review_left_by_user_image_link' => $guestTeacherReviewUserImageLink,
                    'guest_teacher_review_left_by_user_abb' => $guestTeacherReviewUserAbb,
                    'guest_teacher_review_date' => $guestTeacherReviewDate
                ));
            }

            if (isset($responseListOfCandidateReviews)) {
                return $responseListOfCandidateReviews;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }

    }

    public function initializeGuestTeacherReview($vacancyShortlistedId)
    {
        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $userId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
        $todayDate = getTodayDate();
        $dateCreated = getServerTimeComplete();
        $thirtyDaysFromTodayDate = new DateTime($todayDate);
        $thirtyDaysFromTodayDate->modify('+10 day');
        $review = 3;
        $reviewLeft = 0;
        $isLive = 0;
        $isDeleted = 0;
        $title = "";
        $description = "";
        $guestTeacherUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
        $jobProfileId = $this->getJobProfileIdFromUserId($guestTeacherUserId);
        $guestTeacherSubjectId = $this->getGuestTeacherSubjectIdFromSubjectIdAndJobProfileId($subjectId, $jobProfileId, $isDeleted);

        $stmt = $this->con->prepare("INSERT INTO guest_teacher_reviews (vacancy_shortlisted_id,guest_teacher_subject_id,vacancy_id,
        is_deleted,title,description,is_live,date_live,review_left,teacher_user_id,subject_id,date_modified,date_created,review) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
        $stmt->bind_param("iiiissisiiissi", $vacancyShortlistedId, $guestTeacherSubjectId, $vacancyId, $isDeleted, $title,
            $description, $isLive, $reviewLeft, $userId, $subjectId, $dateCreated, $dateCreated, $review);
        if ($stmt->execute()) {
            $stmt->close();
        } else {
            $stmt->close();
        }
    }

    public function approveCandidate($vacancyShortlistedId)
    {
        $isApproved = 1;
        $isDeleted = $this->getIsDeletedFromVacancyShortlistedId($vacancyShortlistedId);
        if (is_bool($isDeleted)) {
            return false;
        } else {
            if ($isDeleted > 0) {
                return false;
            } else {
                if ($this->setIsApprovedFromVacancyShortlistedId($isApproved, $vacancyShortlistedId)) {
                    $isInterview = 0;
                    $this->setIsInterviewFromVacancyShortlistedId($isInterview, $vacancyShortlistedId);
                    $this->notifyCandidateIsApprovedForVacancy($vacancyShortlistedId);
                    $this->initializeGuestTeacherReview($vacancyShortlistedId);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public function declineCandidate($vacancyShortlistedId)
    {
        $isDeclined = 1;
        $isDeleted = $this->getIsDeletedFromVacancyShortlistedId($vacancyShortlistedId);
        if (is_bool($isDeleted)) {
            return false;
        } else {
            if ($isDeleted > 0) {
                return false;
            } else {
                if ($this->setIsDeclineFromVacancyShortlistedId($isDeclined, $vacancyShortlistedId)) {
                    $isInterview = 0;
                    $this->setIsInterviewFromVacancyShortlistedId($isInterview, $vacancyShortlistedId);
                    $this->notifyCandidateIsDeclinedForVacancy($vacancyShortlistedId);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public function interviewCandidate($vacancyShortlistedId, $interviewDate, $interviewTime)
    {
        $isDeleted = $this->getIsDeletedFromVacancyShortlistedId($vacancyShortlistedId);
        if (is_bool($isDeleted)) {
            return false;
        } else {
            if ($isDeleted > 0) {
                return false;
            } else {
                if ($this->getIsInterviewFromVacancyShortlistedId($vacancyShortlistedId) > 0) {
                    return false;
                } else {
                    if ($this->setInterviewDateFromVacancyShortlistedId($interviewDate, $vacancyShortlistedId)) {
                        if ($this->setInterviewTimeFromVacancyShortlistedId($interviewTime, $vacancyShortlistedId)) {
                            if ($this->addInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId)) {
                                $isInterview = 1;
                                if ($this->setIsInterviewFromVacancyShortlistedId($isInterview, $vacancyShortlistedId)) {
                                    $this->notifyCandidateOfInterview($vacancyShortlistedId, $interviewDate, $interviewTime);
                                    return true;
                                } else {
                                    $this->removeInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);
                                    return false;
                                }
                            } else {
                                return false;
                            }
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public function leaveGuestTeacherReview($guestTeacherReviewId, $reviewTitle, $reviewDescription, $review, $userId, $isDeleted)
    {
        $vacancy = new vacancy();
        $isLive = $vacancy->getIsLiveFromGuestTeacherReviewId($guestTeacherReviewId);

        if (is_bool($isLive)) {
            return false;
        } else {
            if ($isLive > 0) {
                try {
                    $stmt = $this->con->prepare("UPDATE guest_teacher_reviews SET title = ?,description = ?,review = ?,date_modified = ?, user_id = ? 
                     , is_deleted = ? WHERE guest_teacher_reviews.guest_teacher_review_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("ssisiii", $reviewTitle, $reviewDescription, $review, $dateModified, $userId, $guestTeacherReviewId, $isDeleted);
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
            } else {
                return false;
            }
        }
    }

    private function getIsLiveFromGuestTeacherReviewId($guestTeacherReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_live FROM guest_teacher_reviews WHERE guest_teacher_review_id = ?;");
            $stmt->bind_param("i", $guestTeacherReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLive);
                $stmt->fetch();
                $stmt->close();
                return $isLive;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getVacancyIdFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_id FROM vacancy_replies WHERE vacancy_reply_id= ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_reply_id FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyReplyId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyReplyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCandidateReviewsLeftBySchoolVacancies($schoolId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $queryListOfPrimeSchoolVacancies = "select vacancy_id from vacancy_prime_school where prime_school_id = $schoolId order by date_modified desc;";
            $resultListOfPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfPrimeSchoolVacancies);
            $responseListOfCandidateReviewsSchoolVacanciesLeft = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    $isDeleted = 0;
                    $isLive = 1;
                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $queryListOfPrimeSchoolGuestTeacherReviews = "select vacancy_shortlisted_id, guest_teacher_review_id, review_left, date_created, 
                    review, title, description from guest_teacher_reviews where vacancy_id = $vacancyId and is_deleted = $isDeleted 
                    and is_live = $isLive order by date_modified;";
                    $resultListOfPrimeSchoolGuestTeacherReviews = mysqli_query($this->con, $queryListOfPrimeSchoolGuestTeacherReviews);

                    while ($row = mysqli_fetch_array($resultListOfPrimeSchoolGuestTeacherReviews)) {
                        $vacancyShortlistedId = $row['vacancy_shortlisted_id'];
                        $guestTeacherReviewId = $row['guest_teacher_review_id'];
                        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
                        $candidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                        $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                        $candidateUserPic = $user->getUserPic($candidateUserId);
                        $candidateHiredForThePostOf = "Hired for the post of - " . $vacancySubjectTitle . " teacher";
                        $reviewLeft = $row['review_left'];
                        $guestTeacherReviewDateApproved = getTimeAgo($row['date_created']);
                        $review = $row['review'];

                        if ($reviewLeft > 0) {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => $row['title'],
                                '3' => $row['description'],
                                '4' => $review,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        } else {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => "",
                                '3' => "",
                                '4' => 3,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        }

                    }
                }
            }
            if (isset($responseListOfCandidateReviewsSchoolVacanciesLeft)
            ) {
                return $responseListOfCandidateReviewsSchoolVacanciesLeft;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCandidateReviewsLeftByStudentVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $queryListOfPrimeStudentVacancies = "select vacancy_id from vacancy_prime_student where created_by_student_id = $userAccountId;";
            $resultListOfPrimeStudentVacancies = mysqli_query($this->con, $queryListOfPrimeStudentVacancies);
            $responseListOfCandidateReviewsSchoolVacanciesLeft = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    $isDeleted = 0;
                    $isLive = 1;
                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $queryListOfPrimeSchoolGuestTeacherReviews = "select vacancy_shortlisted_id, guest_teacher_review_id, review_left, review,
                    title, description from guest_teacher_reviews where vacancy_id = $vacancyId and is_deleted = $isDeleted 
                    and is_live = $isLive order by date_modified;";
                    $resultListOfPrimeSchoolGuestTeacherReviews = mysqli_query($this->con, $queryListOfPrimeSchoolGuestTeacherReviews);

                    while ($row = mysqli_fetch_array($resultListOfPrimeSchoolGuestTeacherReviews)) {
                        $vacancyShortlistedId = $row['vacancy_shortlisted_id'];
                        $guestTeacherReviewId = $row['guest_teacher_review_id'];
                        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
                        $candidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                        $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                        $candidateUserPic = $user->getUserPic($candidateUserId);
                        $candidateHiredForThePostOf = "Hired for the post of - " . $vacancySubjectTitle . " teacher";
                        $reviewLeft = $row['review_left'];
                        $guestTeacherReviewDateApproved = getTimeAgo($row['date_created']);
                        $review = $row['review'];

                        if ($reviewLeft > 0) {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => $row['title'],
                                '3' => $row['description'],
                                '4' => $review,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        } else {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => "",
                                '3' => "",
                                '4' => 3,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        }

                    }
                }
            }
            if (isset($responseListOfCandidateReviewsSchoolVacanciesLeft)
            ) {
                return $responseListOfCandidateReviewsSchoolVacanciesLeft;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCandidateReviewsLeftByGuardianVacancies($userAccountId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $queryListOfPrimeGuardianVacancies = "select vacancy_id from vacancy_prime_guardian where created_by_guardian_id = $userAccountId;";
            $resultListOfPrimeGuardianVacancies = mysqli_query($this->con, $queryListOfPrimeGuardianVacancies);
            $responseListOfCandidateReviewsSchoolVacanciesLeft = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardianVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    $isDeleted = 0;
                    $isLive = 1;
                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $queryListOfPrimeSchoolGuestTeacherReviews = "select vacancy_shortlisted_id, guest_teacher_review_id, review_left, date_created, 
                    review, title, description from guest_teacher_reviews where vacancy_id = $vacancyId and is_deleted = $isDeleted 
                    and is_live = $isLive order by date_modified;";
                    $resultListOfPrimeSchoolGuestTeacherReviews = mysqli_query($this->con, $queryListOfPrimeSchoolGuestTeacherReviews);

                    while ($row = mysqli_fetch_array($resultListOfPrimeSchoolGuestTeacherReviews)) {
                        $vacancyShortlistedId = $row['vacancy_shortlisted_id'];
                        $guestTeacherReviewId = $row['guest_teacher_review_id'];
                        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
                        $candidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                        $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                        $candidateUserPic = $user->getUserPic($candidateUserId);
                        $candidateHiredForThePostOf = "Hired for the post of - " . $vacancySubjectTitle . " teacher";
                        $reviewLeft = $row['review_left'];
                        $guestTeacherReviewDateApproved = getTimeAgo($row['date_created']);
                        $review = $row['review'];

                        if ($reviewLeft > 0) {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => $row['title'],
                                '3' => $row['description'],
                                '4' => $review,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        } else {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => "",
                                '3' => "",
                                '4' => 3,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        }

                    }
                }
            }
            if (isset($responseListOfCandidateReviewsSchoolVacanciesLeft)
            ) {
                return $responseListOfCandidateReviewsSchoolVacanciesLeft;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCandidateReviewsLeftByGuestParentVacancies($userId)
    {
        try {
            $user = new user();
            $subject = new subject();
            $queryListOfGuestParentVacancies = "select vacancy_id from vacancy_guest_parent where created_by_user_id = $userId;";
            $resultListOfGuestParentVacancies = mysqli_query($this->con, $queryListOfGuestParentVacancies);
            $responseListOfCandidateReviewsSchoolVacanciesLeft = array();
            while ($row = mysqli_fetch_array($resultListOfGuestParentVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    $isDeleted = 0;
                    $isLive = 1;
                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $queryListOfPrimeSchoolGuestTeacherReviews = "select vacancy_shortlisted_id, guest_teacher_review_id, review_left, date_created, 
                    review, title, description from guest_teacher_reviews where vacancy_id = $vacancyId and is_deleted = $isDeleted 
                    and is_live = $isLive order by date_modified;";
                    $resultListOfPrimeSchoolGuestTeacherReviews = mysqli_query($this->con, $queryListOfPrimeSchoolGuestTeacherReviews);

                    while ($row = mysqli_fetch_array($resultListOfPrimeSchoolGuestTeacherReviews)) {
                        $vacancyShortlistedId = $row['vacancy_shortlisted_id'];
                        $guestTeacherReviewId = $row['guest_teacher_review_id'];
                        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
                        $candidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                        $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                        $candidateUserPic = $user->getUserPic($candidateUserId);
                        $candidateHiredForThePostOf = "Hired for the post of - " . $vacancySubjectTitle . " teacher";
                        $reviewLeft = $row['review_left'];
                        $guestTeacherReviewDateApproved = getTimeAgo($row['date_created']);
                        $review = $row['review'];

                        if ($reviewLeft > 0) {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => $row['title'],
                                '3' => $row['description'],
                                '4' => $review,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        } else {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => "",
                                '3' => "",
                                '4' => 3,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        }

                    }
                }
            }
            if (isset($responseListOfCandidateReviewsSchoolVacanciesLeft)
            ) {
                return $responseListOfCandidateReviewsSchoolVacanciesLeft;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCandidateReviewsLeftByGuestSchoolVacancies()
    {
        try {
            $user = new user();
            $subject = new subject();
            $queryListOfGuestSchoolVacancies = "SELECT vacancy_id FROM vacancy_guest_school;";
            $resultListOfGuestSchoolVacancies = mysqli_query($this->con, $queryListOfGuestSchoolVacancies);
            $responseListOfCandidateReviewsSchoolVacanciesLeft = array();

            while ($row = mysqli_fetch_array($resultListOfGuestSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];

                if ($this->getIsDeletedFromVacancyId($vacancyId) > 0) {
                } else {
                    $isDeleted = 0;
                    $isLive = 1;
                    $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);
                    $vacancySubjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

                    $queryListOfPrimeSchoolGuestTeacherReviews = "select vacancy_shortlisted_id, guest_teacher_review_id, review_left, date_created, 
                    review, title, description from guest_teacher_reviews where vacancy_id = $vacancyId and is_deleted = $isDeleted 
                    and is_live = $isLive order by date_modified;";
                    $resultListOfPrimeSchoolGuestTeacherReviews = mysqli_query($this->con, $queryListOfPrimeSchoolGuestTeacherReviews);

                    while ($row = mysqli_fetch_array($resultListOfPrimeSchoolGuestTeacherReviews)) {
                        $vacancyShortlistedId = $row['vacancy_shortlisted_id'];
                        $guestTeacherReviewId = $row['guest_teacher_review_id'];
                        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
                        $candidateUserId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
                        $candidateUserName = $user->getUserNameFromUserId($candidateUserId);
                        $candidateUserPic = $user->getUserPic($candidateUserId);
                        $candidateHiredForThePostOf = "Hired for the post of - " . $vacancySubjectTitle . " teacher";
                        $reviewLeft = $row['review_left'];
                        $guestTeacherReviewDateApproved = getTimeAgo($row['date_created']);
                        $review = $row['review'];

                        if ($reviewLeft > 0) {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => $row['title'],
                                '3' => $row['description'],
                                '4' => $review,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        } else {
                            array_push($responseListOfCandidateReviewsSchoolVacanciesLeft, array(
                                '1' => $guestTeacherReviewId,
                                '2' => "",
                                '3' => "",
                                '4' => 3,
                                '5' => $candidateUserName,
                                '6' => $candidateUserPic,
                                '7' => $candidateHiredForThePostOf,
                                '8' => $reviewLeft,
                                '9' => $guestTeacherReviewDateApproved
                            ));
                        }

                    }
                }
            }
            if (isset($responseListOfCandidateReviewsSchoolVacanciesLeft)
            ) {
                return $responseListOfCandidateReviewsSchoolVacanciesLeft;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addSubjectGuestTeacher($subjectId, $exp, $salaryPerLecture, $userId)
    {
        $jobProfileId = $this->getJobProfileIdFromUserId($userId);
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_teacher_subjects (job_profile_id,
                subject_id,is_deleted,exp,salary_per_lecture,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiiiss", $jobProfileId, $subjectId, $isDeleted, $exp, $salaryPerLecture, $dateCreated, $dateCreated);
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

    public function removeSubjectGuestTeacher($guestTeacherSubjectId)
    {
        $isDeleted = 1;
        try {
            $stmt = $this->con->prepare("UPDATE guest_teacher_subjects SET is_deleted=?,date_modified = ? 
            WHERE guest_teacher_subjects.guest_teacher_subject_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $guestTeacherSubjectId);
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

    public function listOfSubjectsGuestTeacher($userId)
    {
        if ($this->checkIfUserIdExistsInJobProfile($userId)) {
            $jobProfileId = $this->getJobProfileIdFromUserId($userId);
            $subject = new subject();
            try {
                $queryListOfSubjectsGuestTeacher = "SELECT subject_id, guest_teacher_subject_id, exp, salary_per_lecture
                FROM guest_teacher_subjects WHERE job_profile_id = $jobProfileId;";
                $resultListOfSubjectsGuestTeacher = mysqli_query($this->con, $queryListOfSubjectsGuestTeacher);
                $responseListOfSubjectsGuestTeacher = array();
                while ($row = mysqli_fetch_array($resultListOfSubjectsGuestTeacher)) {

                    $subjectId = $row['subject_id'];
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    array_push($responseListOfSubjectsGuestTeacher, array(
                        '1' => $row['guest_teacher_subject_id'],
                        '2' => $subjectTitle,
                        '3' => $subjectHasImage,
                        '4' => $subjectImageLink,
                        '5' => $subjectAbb,
                        '6' => $row['exp'],
                        '7' => $row['salary_per_lecture']
                    ));
                }
                if (isset($responseListOfSubjectsGuestTeacher)) {
                    return $responseListOfSubjectsGuestTeacher;
                } else {
                    return false;
                }
            } catch
            (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            return false;
        }
    }

    public function applyVacancyAfterSubjectCreation($vacancyId, $room, $subjectId, $exp,
                                                     $salaryPerLecture, $userId, $messageFirebaseId)
    {
        try {
            $vacancy = new vacancy();
            if ($vacancy->addSubjectGuestTeacher($subjectId, $exp, $salaryPerLecture, $userId)) {
                if ($vacancy->createVacancyReplyCandidateEntry($vacancyId, $userId)) {
                    $vacancyReplyId = $vacancy->getVacancyReplyIdFromVacancyIdAndUserId($vacancyId, $userId);
                    $vacancy->createVacancyMessageListCandidateEntry($vacancyId, $vacancyReplyId, $room, $userId, $messageFirebaseId);
                    $vacancy->notifyVacancyCreatorOfCandidateApplication($vacancyId, $userId);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function applyVacancy($vacancyId, $room, $userId, $messageFirebaseId)
    {
        $result = array();
        $result['result'] = true;
        $result['message'] = "";
        try {
            $vacancy = new vacancy();
            if ($vacancy->getIsClosedFromVacancyId($vacancyId) > 0) {
                $result['result'] = false;
                $result['message'] = "Vacancy was closed!";
                return $result;
            } else {
                if ($vacancy->getIsDeletedFromVacancyId($vacancyId) > 0) {
                    $result['result'] = false;
                    $result['message'] = "Vacancy was deleted!";
                    return $result;
                } else {
                    if ($vacancy->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId)) {
                        /* TODO Check is deleted.
                        If user as deleted and not rejected
                        then un delete .. user rejoined vacancy */
                        $result['result'] = false;
                        $result['message'] = "You have already applied for this vacancy !";
                        return $result;
                    } else {
                        if ($vacancy->checkIfUserIdExistsInJobProfile($userId)) {
                            $jobProfileId = $vacancy->getJobProfileIdFromUserId($userId);
                            $subjectId = $vacancy->getSubjectIdFromVacancyId($vacancyId);
                            if ($vacancy->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($subjectId, $jobProfileId)) {
                                if ($vacancy->userExistsUnDeletedInVacancyReply($vacancyId, $userId)) {
                                    $vacancyReplyId = $vacancy->getVacancyReplyIdFromVacancyIdAndUserId($vacancyId, $userId);
                                    if ($vacancy->userExistsUnDeletedInVacancyMessagesList($vacancyId, $vacancyReplyId)) {
                                        $result['result'] = false;
                                        $result['message'] = "You have already applied for this vacancy !";
                                        return $result;
                                    } else {
                                        if ($vacancy->createVacancyMessageListCandidateEntry($vacancyId, $vacancyReplyId, $room, $userId, $messageFirebaseId)) {
                                            $vacancy->notifyVacancyCreatorOfCandidateApplication($vacancyId, $userId);
                                            $result['result'] = true;
                                            $result['message'] = "";
                                            return $result;
                                        } else {
                                            $result['result'] = false;
                                            $result['message'] = "Internal server error. Unable to create existing user in vacancy chat. Please try again !";
                                            return $result;
                                        }
                                    }
                                } else {
                                    if ($vacancy->createVacancyReplyCandidateEntry($vacancyId, $userId)) {
                                        $vacancyReplyId = $vacancy->getVacancyReplyIdFromVacancyIdAndUserId($vacancyId, $userId);
                                        if ($vacancy->createVacancyMessageListCandidateEntry($vacancyId, $vacancyReplyId, $room, $userId, $messageFirebaseId)) {
                                            $vacancy->notifyVacancyCreatorOfCandidateApplication($vacancyId, $userId);
                                            $result['result'] = true;
                                            $result['message'] = "";
                                            return $result;
                                        } else {
                                            $result['result'] = false;
                                            $result['message'] = "Internal server error. Unable to create user in vacancy chat. Please try again !";
                                            return $result;
                                        }
                                    } else {
                                        $result['result'] = false;
                                        $result['message'] = "Internal server error. Please try again !";
                                        return $result;
                                    }
                                }
                            } else {
                                $salaryPerLecture = $vacancy->getSalaryPerLectureMinimumFromVacancyId($vacancyId);
                                $exp = $vacancy->getExpYearsMinFromVacancyId($vacancyId);
                                if ($vacancy->applyVacancyAfterSubjectCreation($vacancyId, $room, $subjectId, $exp, $salaryPerLecture, $userId, $messageFirebaseId)) {
                                    $result['result'] = true;
                                    $result['message'] = "";
                                    return $result;
                                } else {
                                    $result['result'] = false;
                                    $result['message'] = "Internal server error. Please try again !";
                                    return $result;
                                }
                            }
                        } else {
                            $result['result'] = false;
                            $result['message'] = "You do not have a job profile. Please create one and try again !";
                            return $result;
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            $result['result'] = false;
            $result['message'] = "Internal server error. Please try again !";
            return $result;
        }
    }

    public function createShortlistedCandidateEntry($vacancyReplyId)
    {
        try {
            $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
            $stmt = $this->con->prepare("INSERT INTO vacancy_shortlisted (vacancy_reply_id,
                is_interview,interview_date,interview_time,interview_reminder_notification,post_interview_notification,
                is_decline,interview_number,is_approved,is_deleted,date_created,date_modified,vacancy_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isInterview = 0;
            $interviewDate = getTodayDate();
            $interviewTime = getSimpleTime();
            $interviewReminderNotification = 0;
            $postInterviewNotification = 0;
            $isDecline = 0;
            $interviewNumber = 0;
            $isApproved = 0;

            $stmt->bind_param("iissiiiiiissi", $vacancyReplyId, $isInterview, $interviewDate, $interviewTime,
                $interviewReminderNotification, $postInterviewNotification, $isDecline, $interviewNumber, $isApproved, $isDeleted,
                $dateCreated, $dateCreated, $vacancyId);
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

    public function createVacancyReplyCandidateEntry($vacancyId, $candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy_replies ( vacancy_id,candidate_user_id,is_deleted,is_shortlisted,
            is_rejected,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isRejected = 0;
            $isShortlisted = 0;
            $stmt->bind_param("iiiiiss", $vacancyId, $candidateUserId, $isDeleted, $isShortlisted, $isRejected, $dateCreated, $dateCreated);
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

    public function createVacancyMessageListCandidateEntry($vacancyId, $vacancyReplyId, $room, $userId, $messageFirebaseId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy_messages_list (vacancy_id,vacancy_reply_id,room,total_message_count,
            last_message,is_closed,is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isClosed = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("iisisiiss", $vacancyId, $vacancyReplyId, $room, $totalMessageCount, $lastMessage, $isClosed, $isDeleted,
                $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $vacancyMessageListId = mysqli_insert_id($this->con);
                $vacancy = new vacancy();
                $message = "Hi, I am interested in your vacancy !";
                $messageType = "text";
                $isPrime = 0;
                $userPrimeId = 0;
                $userAccountId = 0;
                $userSubAccountType = "Guest";
                $vacancy->addToTotalApplicantCountOfVacancy($vacancyId);
                $isCandidate = 1;
                $vacancyMessageUserId = $vacancy->createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);
                $vacancy->messageChatVacancy($vacancyMessageListId, $messageFirebaseId, $message, $messageType, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    private function addToTotalApplicantCountOfVacancy($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy SET number_of_applicants = (number_of_applicants + 1),
            date_modified = ? WHERE vacancy.vacancy_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $vacancyId);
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

    public function cancelApplication($vacancyMessageListId, $userId)
    {
        try {
            $vacancy = new vacancy();
            $vacancyReplyId = $vacancy->getVacancyReplyIdFromVacancyMessageListId($vacancyMessageListId);
            $isDeleted = 1;
            if ($vacancy->setIsDeletedFromVacancyReplyId($isDeleted, $vacancyReplyId)) {
                if ($vacancy->setIsDeletedFromVacancyMessageListId($isDeleted, $vacancyMessageListId)) {
                    $vacancyId = $vacancy->getVacancyIdFromVacancyReplyId($vacancyReplyId);
                    $vacancy->notifyVacancyCreatorOfCandidateDeclined($vacancyId, $userId);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function subtractTotalApplicantCountOfVacancy($vacancyId)
    {
        $vacancy = new vacancy();
        if ($vacancy->getNumberOfApplicantsFromVacancyId($vacancyId) > 0) {
            try {
                $stmt = $this->con->prepare("UPDATE vacancy SET number_of_applicants = (number_of_applicants - 1),
            date_modified = ? WHERE vacancy.vacancy_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("si", $dateModified, $vacancyId);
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
        } else {
            return false;
        }
    }

    private function getLocalAddressFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT local_address FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($localAddress);
                $stmt->fetch();
                $stmt->close();
                return $localAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getDescriptionFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($description);
                $stmt->fetch();
                $stmt->close();
                return $description;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStreamIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT stream_id FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getCourseIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_id FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseId);
                $stmt->fetch();
                $stmt->close();
                return $courseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCourseYearIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_year_id FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearId);
                $stmt->fetch();
                $stmt->close();
                return $courseYearId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSubjectIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getSalaryPerLectureMinimumFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_per_lecture_minimum FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryPerLectureMinimum);
                $stmt->fetch();
                $stmt->close();
                return $salaryPerLectureMinimum;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSalaryPerLectureMaximumFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_per_lecture_maximum FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryPerLectureMaximum);
                $stmt->fetch();
                $stmt->close();
                return $salaryPerLectureMaximum;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExpYearsMinFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exp_years_min FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($expYearsMin);
                $stmt->fetch();
                $stmt->close();
                return $expYearsMin;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExpYearsMaxFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exp_years_max FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($expYearsMax);
                $stmt->fetch();
                $stmt->close();
                return $expYearsMax;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStartTimeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_time FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($startTime);
                $stmt->fetch();
                $stmt->close();
                return $startTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEndTimeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_time FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($endTime);
                $stmt->fetch();
                $stmt->close();
                return $endTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfHoursFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_hours FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfHours);
                $stmt->fetch();
                $stmt->close();
                return $numberOfHours;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyHasImageFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_has_image FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyHasImage);
                $stmt->fetch();
                $stmt->close();
                return $vacancyHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyImageLinkFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_image_link FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyImageLink);
                $stmt->fetch();
                $stmt->close();
                return $vacancyImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyLatitudeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_latitude FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyLatitude);
                $stmt->fetch();
                $stmt->close();
                return $vacancyLatitude;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyLongitudeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_longitude FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyLongitude);
                $stmt->fetch();
                $stmt->close();
                return $vacancyLongitude;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getIsClosedFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getNumberOfApplicantsFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_applicants FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApplicants);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApplicants;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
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

    private function getDateModifiedFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateModified);
                $stmt->fetch();
                $stmt->close();
                return $dateModified;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateClosedFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_closed FROM vacancy WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateClosed);
                $stmt->fetch();
                $stmt->close();
                return $dateClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_id FROM vacancy_guest_parent WHERE vacancy_id = ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM vacancy_guest_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM vacancy_guest_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM vacancy_guest_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getVacancyPrimeSchoolClosedByUserPrimeIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT closed_by_user_prime_id FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($closedByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $closedByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyPrimeSchoolClosedByUserAccountIdFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT closed_by_user_account_id FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($closedByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $closedByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyPrimeSchoolClosedByUserSubAccountTypeFromVacancyId($vacancyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT closed_by_user_sub_account_type FROM vacancy_prime_school WHERE vacancy_id= ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($closedByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $closedByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getInterviewNumberFromVacancyReplyId($vacancyReplyId)
    {
        $vacancyShortlistedId = $this->getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId);
        try {
            $stmt = $this->con->prepare("SELECT interview_number FROM vacancy_shortlisted WHERE vacancy_shortlisted_id= ?;");
            $stmt->bind_param("i", $vacancyShortlistedId);
            if ($stmt->execute()) {
                $stmt->bind_result($interviewNumber);
                $stmt->fetch();
                $stmt->close();
                return $interviewNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getVacancyShortlistedIdFromVacancyReplyId($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_shortlisted_id FROM vacancy_shortlisted WHERE vacancy_reply_id= ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyShortlistedId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyShortlistedId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createdAndGetOrGetVacancyMessageUserId($vacancyMessageListId, $isCandidate, $isPrime, $userId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
            return $vacancyMessageUserId;
        } else {
            if ($this->createVacancyMessageUser($vacancyMessageListId, $isCandidate, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
                if ($this->userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
                    return $vacancyMessageUserId;
                } else {
                    return "here";
                }
            } else {
                return "here 2";
            }
        }
    }

    private function userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($isPrime > 0) {
            $stmt = $this->con->prepare("SELECT vacancy_message_user_prime_id FROM vacancy_message_users_prime WHERE user_prime_id = ? AND user_account_id = ? 
            AND user_sub_account_type = ?;");
            $stmt->bind_param("iis", $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                $stmt->close();
                return false;
            }
        } else {
            $stmt = $this->con->prepare("SELECT vacancy_message_user_id FROM vacancy_message_users WHERE vacancy_message_list_id = ? AND user_id = ? AND is_prime = ?;");
            $stmt->bind_param("iii", $vacancyMessageListId, $userId, $isPrime);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    private function getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($isPrime > 0) {
            $stmt = $this->con->prepare("SELECT vacancy_message_user_id FROM vacancy_message_users_prime WHERE user_prime_id = ? AND user_account_id = ? 
            AND user_sub_account_type = ?;");
            $stmt->bind_param("iis", $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyMessageUserId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyMessageUserId;
            } else {
                $stmt->close();
                return false;
            }
        } else {
            $stmt = $this->con->prepare("SELECT vacancy_message_user_id FROM vacancy_message_users WHERE vacancy_message_list_id = ? AND user_id = ? AND is_prime = ?;");
            $stmt->bind_param("iii", $vacancyMessageListId, $userId, $isPrime);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyMessageUserId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyMessageUserId;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    private function createVacancyMessageUser($vacancyMessageListId, $isCandidate, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($isPrime > 0) {
            try {
                $stmt = $this->con->prepare("INSERT INTO vacancy_message_users (vacancy_message_list_id,user_id,
                is_prime,is_deleted,mute_by_user,message_read_count,is_candidate,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $muteByUser = 0;
                $messageReadCount = 0;
                $stmt->bind_param("iiiiiiiss", $vacancyMessageListId, $userId, $isPrime, $userPrimeId, $isDeleted, $muteByUser, $messageReadCount,
                    $isCandidate, $dateCreated, $dateCreated);
                if ($stmt->execute()) {
                    $vacancyMessageUserId = mysqli_insert_id($this->con);
                    $stmt->close();

                    $stmt = $this->con->prepare("INSERT INTO vacancy_message_users_prime (vacancy_message_user_id,user_prime_id,
                    user_account_id,user_sub_account_type,date_created) VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiss", $vacancyMessageUserId, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated);
                    $stmt->execute();
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    echo "Error: %s.\n" . $stmt->error;
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO vacancy_message_users (vacancy_message_list_id,user_id,
                is_prime,is_deleted,mute_by_user,message_read_count,is_candidate,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $muteByUser = 0;
                $messageReadCount = 0;
                $stmt->bind_param("iiiiiiiss", $vacancyMessageListId, $userId, $isPrime, $isDeleted, $muteByUser,
                    $messageReadCount, $isCandidate, $dateCreated, $dateCreated);
                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    echo "Error: %s.\n" . $stmt->error;
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        }
    }

    private function createVacancyChatMessage($vacancyMessageListId, $vacancyMessageUserId, $messageFirebaseId, $message, $messageType,
                                              $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO vacancy_messages (vacancy_message_user_id,vacancy_message_list_id,message,
                message_type,date_created,date_modified, message_firebase_id) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iisssss", $vacancyMessageUserId, $vacancyMessageListId, $message, $messageType, $dateCreated, $dateCreated, $messageFirebaseId);
            if ($stmt->execute()) {
                $stmt->close();
                $user = new user();
                $lastMessage = $user->getLastMessage($message, $messageType);
                $userName = $this->getUserNameFromMessageUserId($vacancyMessageUserId);
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountVacancyMessageList($vacancyMessageListId, $lastMessage);
                $this->setMessageReadCountVacancyMessageUser($vacancyMessageUserId);
                $this->notifyVacancyMessageUsersVacancyChatMessage($vacancyMessageListId, $vacancyMessageUserId,
                    $messageType, $message, $lastMessage, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $this->iAmInThisVacancyMessage($vacancyMessageListId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function iAmInThisVacancyMessage($vacancyMessageListId, $userId, $isPrime,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userOnline = true;
        $activityTag = "vacancy_message_activity";
        $activitySubTag = "vacancy_message_list_id_" . $vacancyMessageListId;
        if ($this->userExistsVacancyMessageUser($vacancyMessageListId, $userId, $isPrime,
            $userPrimeId, $userAccountId, $userSubAccountType)
        ) {
            $vacancyMessageUserId = $this->getVacancyMessageUserId($vacancyMessageListId, $userId, $isPrime,
                $userPrimeId, $userAccountId, $userSubAccountType);
            $this->setMessageReadCountVacancyMessageUser($vacancyMessageUserId);
        }
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    private function getMuteByUserFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT mute_by_user FROM vacancy_message_users WHERE vacancy_message_user_id= ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($muteByUser);
                $stmt->fetch();
                $stmt->close();
                return $muteByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function setMuteByUserFromVacancyMessageUserId($vacancyMessageUserId, $isMuteByUser)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_message_users SET mute_by_user = ?,date_modified = ? 
            WHERE vacancy_message_users.vacancy_message_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isMuteByUser, $dateModified, $vacancyMessageUserId);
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

    private function getUserNameFromMessageUserId($vacancyMessageUserId)
    {
        $user = new user();
        $isPrime = $this->getIsPrimeFromVacancyMessageUserId($vacancyMessageUserId);
        if ($isPrime > 0) {
            $userPrimeId = $this->getUserPrimeIdFromVacancyMessageUserId($vacancyMessageUserId);
            $userAccountId = $this->getUserAccountIdFromVacancyMessageUserId($vacancyMessageUserId);
            $userSubAccountType = $this->getUserSubAccountTypeFromVacancyMessageUserId($vacancyMessageUserId);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $userId = $this->getUserIdFromVacancyMessageUserId($vacancyMessageUserId);

            $userName = $user->getUserNameFromUserId($userId);
        }
        return $userName;
    }

    private function addTotalMessageCountVacancyMessageList($vacancyMessageListId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_messages_list SET total_message_count = (total_message_count + 1),
            last_message = ?,date_modified = ? WHERE vacancy_messages_list.vacancy_message_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $vacancyMessageListId);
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

    private function setMessageReadCountVacancyMessageUser($vacancyMessageUserId)
    {
        try {
            $vacancyMessageListId = $this->getVacancyMessageListIdFromVacancyMessageUserId($vacancyMessageUserId);
            $totalMessageCount = $this->getTotalMessageCountFromVacancyMessageListId($vacancyMessageListId);

            $stmt = $this->con->prepare("UPDATE vacancy_message_users SET message_read_count = ?,date_modified = ? 
            WHERE vacancy_message_users.vacancy_message_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $vacancyMessageUserId);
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

    private function getIsPrimeFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prime FROM vacancy_message_users WHERE vacancy_message_user_id= ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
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

    private function getUserIdFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM vacancy_message_users WHERE vacancy_message_user_id= ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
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

    private function getUserPrimeIdFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM vacancy_message_users_prime WHERE vacancy_message_user_id = ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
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

    private function getUserAccountIdFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM vacancy_message_users_prime WHERE vacancy_message_user_id = ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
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

    private function getUserSubAccountTypeFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM vacancy_message_users_prime WHERE vacancy_message_user_id = ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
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

    private function getVacancyMessageListIdFromVacancyMessageUserId($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_message_list_id FROM vacancy_message_users WHERE vacancy_message_user_id= ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyMessageListId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyMessageListId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalMessageCountFromVacancyMessageListId($vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM vacancy_messages_list WHERE vacancy_message_list_id = ?;");
            $stmt->bind_param("i", $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalMessageCount);
                $stmt->fetch();
                $stmt->close();
                return $totalMessageCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastMessageFromVacancyMessageListId($vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM vacancy_messages_list WHERE vacancy_message_list_id = ?;");
            $stmt->bind_param("i", $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastMessage);
                $stmt->fetch();
                $stmt->close();
                return $lastMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateUserIdFromVacancyMessageListId($vacancyMessageListId)
    {
        $isCandidate = 1;
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM vacancy_message_users WHERE vacancy_message_list_id = ? AND is_candidate = ?;");
            $stmt->bind_param("ii", $vacancyMessageListId, $isCandidate);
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

    private function getVacancyMessageUserMessageReadCount($vacancyMessageUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message_read_count FROM vacancy_message_users WHERE vacancy_message_user_id= ?;");
            $stmt->bind_param("i", $vacancyMessageUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($messageReadCount);
                $stmt->fetch();
                $stmt->close();
                return $messageReadCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateHighestQualification($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT highest_qualification FROM job_profile WHERE user_id= ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($highestQualification);
                $stmt->fetch();
                $stmt->close();
                return $highestQualification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateTeachingExpYears($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exp FROM job_profile WHERE user_id= ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($exp);
                $stmt->fetch();
                $stmt->close();
                return $exp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateLastJob($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_job FROM job_profile WHERE user_id = ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastJob);
                $stmt->fetch();
                $stmt->close();
                return $lastJob;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateDateOfBirth($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_birth FROM job_profile WHERE user_id = ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateOfBirth);
                $stmt->fetch();
                $stmt->close();
                return $dateOfBirth;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateAge($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT age FROM job_profile WHERE user_id = ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($age);
                $stmt->fetch();
                $stmt->close();
                return $age;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateBio($candidateUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT bio FROM job_profile WHERE user_id = ?;");
            $stmt->bind_param("i", $candidateUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($bio);
                $stmt->fetch();
                $stmt->close();
                return $bio;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCandidateHasReviews($candidateUserId, $vacancySubjectId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT guest_teacher_review_id FROM guest_teacher_reviews WHERE user_id = ? AND subject_id = ? 
            AND is_deleted = ?;");
        $stmt->bind_param("iii", $candidateUserId, $vacancySubjectId, $isDeleted);
        if ($stmt->execute()) {
            $stmt->store_result();

            if ($stmt->num_rows > 0) {
                $stmt->close();
                return 1;
            } else {
                $stmt->close();
                return 0;
            }
        } else {
            $stmt->close();
            return 0;
        }
    }

    private function getCandidateSubjectTeachingExpYears($vacancySubjectId, $candidateUserId)
    {
        try {
            $isDeleted = 0;
            $jobProfileId = $this->getJobProfileIdFromUserId($candidateUserId);
            $stmt = $this->con->prepare("SELECT exp FROM guest_teacher_subjects WHERE job_profile_id = ? AND subject_id = ? 
            AND is_deleted = ?;");
            $stmt->bind_param("iii", $jobProfileId, $vacancySubjectId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($exp);
                $stmt->fetch();
                $stmt->close();
                return $exp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRoomFromVacancyMessageListId($vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM vacancy_messages_list WHERE vacancy_message_list_id = ?;");
            $stmt->bind_param("i", $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($room);
                $stmt->fetch();
                $stmt->close();
                return $room;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyIdFromVacancyMessageListId($vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_id FROM vacancy_messages_list WHERE vacancy_message_list_id = ?;");
            $stmt->bind_param("i", $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyReplyIdFromVacancyMessageListId($vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_reply_id FROM vacancy_messages_list WHERE vacancy_message_list_id= ?;");
            $stmt->bind_param("i", $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyReplyId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyReplyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVacancyCreatorPic($vacancyId)
    {
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        $vacancyCreatorImage = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        return $vacancyCreatorImage;
    }

    private function getVacancyCircleColor($vacancyId)
    {
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $userSubAccountType = "schooladmin";
            }
                break;

            case "prime_student": {
                $userSubAccountType = "student";
            }
                break;

            case "prime_guardian": {
                $userSubAccountType = "guardian";
            }
                break;

            case "guest_school": {
                $userSubAccountType = "main";
            }
                break;

            case "guest_parent": {
                $userSubAccountType = "guest";
            }
                break;

            default: {
                $userSubAccountType = "guest";
            }
                break;
        }
        return $userSubAccountType;
    }

    private function getVacancyReplyIdFromVacancyIdAndUserId($vacancyId, $userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_reply_id FROM vacancy_replies WHERE vacancy_id= ? AND candidate_user_id=?;");
            $stmt->bind_param("ii", $vacancyId, $userId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyReplyId);
                $stmt->fetch();
                $stmt->close();
                return $vacancyReplyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_reply_id FROM vacancy_replies WHERE vacancy_id = ? AND candidate_user_id = ?;");
            $stmt->bind_param("ii", $vacancyId, $userId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    public function userExistsVacancyShortlisted($vacancyReplyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vacancy_shortlisted_id FROM vacancy_shortlisted WHERE vacancy_reply_id = ?;");
            $stmt->bind_param("i", $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    public function userExistsUnDeletedInVacancyMessagesList($vacancyId, $vacancyReplyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT vacancy_message_list_id FROM vacancy_messages_list WHERE vacancy_id = ? AND is_deleted = ? AND vacancy_reply_id = ?;");
            $stmt->bind_param("iii", $vacancyId, $isDeleted, $vacancyReplyId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    public function userExistsUnDeletedInVacancyReply($vacancyId, $userId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT vacancy_reply_id FROM vacancy_replies WHERE vacancy_id = ? AND is_deleted = ? AND candidate_user_id = ?;");
            $stmt->bind_param("iii", $vacancyId, $isDeleted, $userId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    public function manageVacanciesListOfGuestParent($isDeleted)
    {
        try {
            $vacancyType = "guest_parent";
            $queryListOfAllPrimeSchoolVacancies = "select * from vacancy where is_deleted = $isDeleted and type = $vacancyType;";
            $resultListOfAllPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfAllPrimeSchoolVacancies);
            $responseListOfAllPrimeSchoolVacancies = array();
            $subject = new subject();
            $stream = new stream();
            $course = new course();

            while ($row = mysqli_fetch_array($resultListOfAllPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];

                $vacancyStreamId = $row['stream_id'];
                $streamName = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($vacancyStreamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($vacancyStreamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($vacancyStreamId);

                $vacancyCourseId = $row['course_id'];
                $courseName = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $courseAbb = $course->getCourseAbbFromCourseId($vacancyCourseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($vacancyCourseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($vacancyCourseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($vacancyCourseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($vacancyCourseYearId);

                $vacancySubjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($vacancySubjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($vacancySubjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyLocalAddress = $row['local_address'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = $row['date_created'];
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = $row['date_closed'];
                $isDeleted = $row['is_deleted'];

                array_push($responseListOfAllPrimeSchoolVacancies, array(
                    'vacancy_id' => $vacancyId,
                    'vacancy_type' => $vacancyType,
                    'vacancy_title' => $vacancyTitle,
                    'vacancy_description' => $vacancyDescription,
                    'vacancy_abb' => $courseAbb,
                    'vacancy_has_image' => $vacancyHasImage,
                    'vacancy_image_link' => $vacancyImageLink,
                    'salary_per_lecture_minimum' => $vacancySalaryPerLectureMinimum,
                    'salary_per_lecture_maximum' => $vacancySalaryPerLectureMaximum,
                    'exp_years_min' => $vacancyExpYearsMin,
                    'exp_years_max' => $vacancyExpYearsMax,
                    'start_time' => $vacancyStartTime,
                    'end_time' => $vacancyEndTime,

                    'number_of_hours' => $vacancyNumberOfHours,
                    'vacancy_latitude' => $vacancyLatitude,
                    'vacancy_longitude' => $vacancyLongitude,
                    'is_closed' => $vacancyIsClosed,
                    'number_of_applicants' => $vacancyNumberOfApplicants,
                    'vacancy_local_address' => $vacancyLocalAddress,

                    'stream_id' => $vacancyStreamId,
                    'stream_title' => $streamName,
                    'stream_abb' => $streamAbb,
                    'stream_has_image' => $streamHasImage,
                    'stream_image_link' => $streamImageLink,

                    'course_id' => $vacancyCourseId,
                    'course_name' => $courseName,
                    'course_abb' => $courseAbb,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,

                    'course_year_id' => $vacancyCourseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,

                    'subject_id' => $vacancySubjectId,
                    'subject_name' => $subjectName,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'created_by_user_name' => $vacancyCreatedByName,
                    'created_by_user_abb' => $vacancyCreatedByAbb,
                    'created_by_user_sub_account_type' => $vacancyCreatedByUserSubAccountType,
                    'created_by_user_has_image' => $vacancyCreatedByHasImage,
                    'created_by_user_image_link' => $vacancyCreatedByImageLink,
                    'is_deleted' => $isDeleted,
                    'date_closed' => $vacancyDateClosed,
                    'date_created' => $vacancyDateCreated
                ));
            }
            if (isset($responseListOfAllPrimeSchoolVacancies)) {
                return $responseListOfAllPrimeSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageVacanciesListOfGuestSchool($isDeleted)
    {
        try {
            $vacancyType = "guest_school";
            $queryListOfAllPrimeSchoolVacancies = "select * from vacancy where is_deleted = $isDeleted and type = $vacancyType;";
            $resultListOfAllPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfAllPrimeSchoolVacancies);
            $responseListOfAllPrimeSchoolVacancies = array();
            $subject = new subject();
            $stream = new stream();
            $course = new course();

            while ($row = mysqli_fetch_array($resultListOfAllPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];

                $vacancyStreamId = $row['stream_id'];
                $streamName = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($vacancyStreamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($vacancyStreamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($vacancyStreamId);

                $vacancyCourseId = $row['course_id'];
                $courseName = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $courseAbb = $course->getCourseAbbFromCourseId($vacancyCourseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($vacancyCourseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($vacancyCourseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($vacancyCourseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($vacancyCourseYearId);

                $vacancySubjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($vacancySubjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($vacancySubjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyLocalAddress = $row['local_address'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = $row['date_created'];
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = $row['date_closed'];
                $isDeleted = $row['is_deleted'];

                array_push($responseListOfAllPrimeSchoolVacancies, array(
                    'vacancy_id' => $vacancyId,
                    'vacancy_type' => $vacancyType,
                    'vacancy_title' => $vacancyTitle,
                    'vacancy_description' => $vacancyDescription,
                    'vacancy_abb' => $courseAbb,
                    'vacancy_has_image' => $vacancyHasImage,
                    'vacancy_image_link' => $vacancyImageLink,
                    'salary_per_lecture_minimum' => $vacancySalaryPerLectureMinimum,
                    'salary_per_lecture_maximum' => $vacancySalaryPerLectureMaximum,
                    'exp_years_min' => $vacancyExpYearsMin,
                    'exp_years_max' => $vacancyExpYearsMax,
                    'start_time' => $vacancyStartTime,
                    'end_time' => $vacancyEndTime,

                    'number_of_hours' => $vacancyNumberOfHours,
                    'vacancy_latitude' => $vacancyLatitude,
                    'vacancy_longitude' => $vacancyLongitude,
                    'is_closed' => $vacancyIsClosed,
                    'number_of_applicants' => $vacancyNumberOfApplicants,
                    'vacancy_local_address' => $vacancyLocalAddress,

                    'stream_id' => $vacancyStreamId,
                    'stream_title' => $streamName,
                    'stream_abb' => $streamAbb,
                    'stream_has_image' => $streamHasImage,
                    'stream_image_link' => $streamImageLink,

                    'course_id' => $vacancyCourseId,
                    'course_name' => $courseName,
                    'course_abb' => $courseAbb,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,

                    'course_year_id' => $vacancyCourseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,

                    'subject_id' => $vacancySubjectId,
                    'subject_name' => $subjectName,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'created_by_user_name' => $vacancyCreatedByName,
                    'created_by_user_abb' => $vacancyCreatedByAbb,
                    'created_by_user_sub_account_type' => $vacancyCreatedByUserSubAccountType,
                    'created_by_user_has_image' => $vacancyCreatedByHasImage,
                    'created_by_user_image_link' => $vacancyCreatedByImageLink,
                    'is_deleted' => $isDeleted,
                    'date_closed' => $vacancyDateClosed,
                    'date_created' => $vacancyDateCreated
                ));
            }
            if (isset($responseListOfAllPrimeSchoolVacancies)) {
                return $responseListOfAllPrimeSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageVacanciesListOfPrimeSchool($isDeleted)
    {
        try {
            $vacancyType = "prime_school";
            $queryListOfAllPrimeSchoolVacancies = "select * from vacancy where is_deleted = $isDeleted and type = $vacancyType;";
            $resultListOfAllPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfAllPrimeSchoolVacancies);
            $responseListOfAllPrimeSchoolVacancies = array();
            $subject = new subject();
            $stream = new stream();
            $course = new course();

            while ($row = mysqli_fetch_array($resultListOfAllPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];

                $vacancyStreamId = $row['stream_id'];
                $streamName = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($vacancyStreamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($vacancyStreamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($vacancyStreamId);

                $vacancyCourseId = $row['course_id'];
                $courseName = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $courseAbb = $course->getCourseAbbFromCourseId($vacancyCourseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($vacancyCourseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($vacancyCourseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($vacancyCourseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($vacancyCourseYearId);

                $vacancySubjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($vacancySubjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($vacancySubjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyLocalAddress = $row['local_address'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = $row['date_created'];
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = $row['date_closed'];
                $isDeleted = $row['is_deleted'];

                array_push($responseListOfAllPrimeSchoolVacancies, array(
                    'vacancy_id' => $vacancyId,
                    'vacancy_type' => $vacancyType,
                    'vacancy_title' => $vacancyTitle,
                    'vacancy_description' => $vacancyDescription,
                    'vacancy_abb' => $courseAbb,
                    'vacancy_has_image' => $vacancyHasImage,
                    'vacancy_image_link' => $vacancyImageLink,
                    'salary_per_lecture_minimum' => $vacancySalaryPerLectureMinimum,
                    'salary_per_lecture_maximum' => $vacancySalaryPerLectureMaximum,
                    'exp_years_min' => $vacancyExpYearsMin,
                    'exp_years_max' => $vacancyExpYearsMax,
                    'start_time' => $vacancyStartTime,
                    'end_time' => $vacancyEndTime,

                    'number_of_hours' => $vacancyNumberOfHours,
                    'vacancy_latitude' => $vacancyLatitude,
                    'vacancy_longitude' => $vacancyLongitude,
                    'is_closed' => $vacancyIsClosed,
                    'number_of_applicants' => $vacancyNumberOfApplicants,
                    'vacancy_local_address' => $vacancyLocalAddress,

                    'stream_id' => $vacancyStreamId,
                    'stream_title' => $streamName,
                    'stream_abb' => $streamAbb,
                    'stream_has_image' => $streamHasImage,
                    'stream_image_link' => $streamImageLink,

                    'course_id' => $vacancyCourseId,
                    'course_name' => $courseName,
                    'course_abb' => $courseAbb,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,

                    'course_year_id' => $vacancyCourseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,

                    'subject_id' => $vacancySubjectId,
                    'subject_name' => $subjectName,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'created_by_user_name' => $vacancyCreatedByName,
                    'created_by_user_abb' => $vacancyCreatedByAbb,
                    'created_by_user_sub_account_type' => $vacancyCreatedByUserSubAccountType,
                    'created_by_user_has_image' => $vacancyCreatedByHasImage,
                    'created_by_user_image_link' => $vacancyCreatedByImageLink,
                    'is_deleted' => $isDeleted,
                    'date_closed' => $vacancyDateClosed,
                    'date_created' => $vacancyDateCreated
                ));
            }
            if (isset($responseListOfAllPrimeSchoolVacancies)) {
                return $responseListOfAllPrimeSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageVacanciesListOfPrimeStudent($isDeleted)
    {
        try {
            $vacancyType = "prime_student";
            $queryListOfAllPrimeSchoolVacancies = "select * from vacancy where is_deleted = $isDeleted and type = $vacancyType;";
            $resultListOfAllPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfAllPrimeSchoolVacancies);
            $responseListOfAllPrimeSchoolVacancies = array();
            $subject = new subject();
            $stream = new stream();
            $course = new course();

            while ($row = mysqli_fetch_array($resultListOfAllPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];

                $vacancyStreamId = $row['stream_id'];
                $streamName = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($vacancyStreamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($vacancyStreamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($vacancyStreamId);

                $vacancyCourseId = $row['course_id'];
                $courseName = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $courseAbb = $course->getCourseAbbFromCourseId($vacancyCourseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($vacancyCourseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($vacancyCourseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($vacancyCourseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($vacancyCourseYearId);

                $vacancySubjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($vacancySubjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($vacancySubjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyLocalAddress = $row['local_address'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = $row['date_created'];
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = $row['date_closed'];
                $isDeleted = $row['is_deleted'];

                array_push($responseListOfAllPrimeSchoolVacancies, array(
                    'vacancy_id' => $vacancyId,
                    'vacancy_type' => $vacancyType,
                    'vacancy_title' => $vacancyTitle,
                    'vacancy_description' => $vacancyDescription,
                    'vacancy_abb' => $courseAbb,
                    'vacancy_has_image' => $vacancyHasImage,
                    'vacancy_image_link' => $vacancyImageLink,
                    'salary_per_lecture_minimum' => $vacancySalaryPerLectureMinimum,
                    'salary_per_lecture_maximum' => $vacancySalaryPerLectureMaximum,
                    'exp_years_min' => $vacancyExpYearsMin,
                    'exp_years_max' => $vacancyExpYearsMax,
                    'start_time' => $vacancyStartTime,
                    'end_time' => $vacancyEndTime,

                    'number_of_hours' => $vacancyNumberOfHours,
                    'vacancy_latitude' => $vacancyLatitude,
                    'vacancy_longitude' => $vacancyLongitude,
                    'is_closed' => $vacancyIsClosed,
                    'number_of_applicants' => $vacancyNumberOfApplicants,
                    'vacancy_local_address' => $vacancyLocalAddress,

                    'stream_id' => $vacancyStreamId,
                    'stream_title' => $streamName,
                    'stream_abb' => $streamAbb,
                    'stream_has_image' => $streamHasImage,
                    'stream_image_link' => $streamImageLink,

                    'course_id' => $vacancyCourseId,
                    'course_name' => $courseName,
                    'course_abb' => $courseAbb,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,

                    'course_year_id' => $vacancyCourseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,

                    'subject_id' => $vacancySubjectId,
                    'subject_name' => $subjectName,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'created_by_user_name' => $vacancyCreatedByName,
                    'created_by_user_abb' => $vacancyCreatedByAbb,
                    'created_by_user_sub_account_type' => $vacancyCreatedByUserSubAccountType,
                    'created_by_user_has_image' => $vacancyCreatedByHasImage,
                    'created_by_user_image_link' => $vacancyCreatedByImageLink,
                    'is_deleted' => $isDeleted,
                    'date_closed' => $vacancyDateClosed,
                    'date_created' => $vacancyDateCreated
                ));
            }
            if (isset($responseListOfAllPrimeSchoolVacancies)) {
                return $responseListOfAllPrimeSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageVacanciesListOfPrimeGuardian($isDeleted)
    {
        try {
            $vacancyType = "prime_guardian";
            $queryListOfAllPrimeSchoolVacancies = "select * from vacancy where is_deleted = $isDeleted and type = $vacancyType;";
            $resultListOfAllPrimeSchoolVacancies = mysqli_query($this->con, $queryListOfAllPrimeSchoolVacancies);
            $responseListOfAllPrimeSchoolVacancies = array();
            $subject = new subject();
            $stream = new stream();
            $course = new course();

            while ($row = mysqli_fetch_array($resultListOfAllPrimeSchoolVacancies)) {
                $vacancyId = $row['vacancy_id'];
                $vacancyType = $row['type'];
                $vacancyCreatedByName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyCreatedByUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $vacancyTitle = $row['title'];
                $vacancyDescription = $row['description'];

                $vacancyStreamId = $row['stream_id'];
                $streamName = $stream->getStreamTitleFromStreamId($vacancyStreamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($vacancyStreamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($vacancyStreamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($vacancyStreamId);

                $vacancyCourseId = $row['course_id'];
                $courseName = $course->getCourseTitleFromCourseId($vacancyCourseId);
                $courseAbb = $course->getCourseAbbFromCourseId($vacancyCourseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($vacancyCourseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($vacancyCourseId);

                $vacancyCourseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($vacancyCourseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($vacancyCourseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($vacancyCourseYearId);

                $vacancySubjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($vacancySubjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($vacancySubjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($vacancySubjectId);

                $vacancySalaryPerLectureMinimum = $row['salary_per_lecture_minimum'];
                $vacancySalaryPerLectureMaximum = $row['salary_per_lecture_maximum'];
                $vacancyExpYearsMin = $row['exp_years_min'];
                $vacancyExpYearsMax = $row['exp_years_max'];
                $vacancyStartTime = $row['start_time'];
                $vacancyEndTime = $row['end_time'];
                $vacancyNumberOfHours = $row['number_of_hours'];
                $vacancyHasImage = $row['vacancy_has_image'];
                $vacancyImageLink = $row['vacancy_image_link'];
                $vacancyLatitude = $row['vacancy_latitude'];
                $vacancyLongitude = $row['vacancy_longitude'];
                $vacancyLocalAddress = $row['local_address'];
                $vacancyNumberOfApplicants = $row['number_of_applicants'];
                $vacancyDateCreated = $row['date_created'];
                $vacancyIsClosed = $row['is_closed'];
                $vacancyDateClosed = $row['date_closed'];
                $isDeleted = $row['is_deleted'];

                array_push($responseListOfAllPrimeSchoolVacancies, array(
                    'vacancy_id' => $vacancyId,
                    'vacancy_type' => $vacancyType,
                    'vacancy_title' => $vacancyTitle,
                    'vacancy_description' => $vacancyDescription,
                    'vacancy_abb' => $courseAbb,
                    'vacancy_has_image' => $vacancyHasImage,
                    'vacancy_image_link' => $vacancyImageLink,
                    'salary_per_lecture_minimum' => $vacancySalaryPerLectureMinimum,
                    'salary_per_lecture_maximum' => $vacancySalaryPerLectureMaximum,
                    'exp_years_min' => $vacancyExpYearsMin,
                    'exp_years_max' => $vacancyExpYearsMax,
                    'start_time' => $vacancyStartTime,
                    'end_time' => $vacancyEndTime,

                    'number_of_hours' => $vacancyNumberOfHours,
                    'vacancy_latitude' => $vacancyLatitude,
                    'vacancy_longitude' => $vacancyLongitude,
                    'is_closed' => $vacancyIsClosed,
                    'number_of_applicants' => $vacancyNumberOfApplicants,
                    'vacancy_local_address' => $vacancyLocalAddress,

                    'stream_id' => $vacancyStreamId,
                    'stream_title' => $streamName,
                    'stream_abb' => $streamAbb,
                    'stream_has_image' => $streamHasImage,
                    'stream_image_link' => $streamImageLink,

                    'course_id' => $vacancyCourseId,
                    'course_name' => $courseName,
                    'course_abb' => $courseAbb,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,

                    'course_year_id' => $vacancyCourseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,

                    'subject_id' => $vacancySubjectId,
                    'subject_name' => $subjectName,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'created_by_user_name' => $vacancyCreatedByName,
                    'created_by_user_abb' => $vacancyCreatedByAbb,
                    'created_by_user_sub_account_type' => $vacancyCreatedByUserSubAccountType,
                    'created_by_user_has_image' => $vacancyCreatedByHasImage,
                    'created_by_user_image_link' => $vacancyCreatedByImageLink,
                    'is_deleted' => $isDeleted,
                    'date_closed' => $vacancyDateClosed,
                    'date_created' => $vacancyDateCreated
                ));
            }
            if (isset($responseListOfAllPrimeSchoolVacancies)) {
                return $responseListOfAllPrimeSchoolVacancies;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageVacancy()
    {
        $vacancy = new vacancy();

        $isDeleted = 0;
        $isClosed = 0;
        $todayDate = getTodayDate();
        $timeRightNow = getServerTimeComplete();

        $timePostHour = new DateTime($timeRightNow);
        $timePostHour->modify('+ 60 minutes');
        $timePostHour = $timePostHour->format('Y-m-d H:i:s.u');
        $timePostHour = strtotime($timePostHour);

        $timeCurrent = strtotime($timeRightNow);

        $queryListOfVacancies = "select vacancy_id, subject_id, title, type from vacancy where is_deleted = $isDeleted and is_closed = $isClosed;";
        $resultListOfVacancies = mysqli_query($this->con, $queryListOfVacancies);
        while ($row = mysqli_fetch_array($resultListOfVacancies)) {
            $vacancyId = intval($row['vacancy_id']);
            $subjectId = intval($row['subject_id']);
            $vacancyTitle = $row['title'];
            $vacancyType = $row['type'];
            $isInterview = 1;
            $isApproved = 0;
            $isDeclined = 0;

            $queryListOfShortlistedInterViewCandidates = "select vacancy_shortlisted_id, vacancy_reply_id, interview_time, interview_reminder_notification
            from vacancy_shortlisted where is_deleted = $isDeleted and is_interview = $isInterview
            and is_approved = $isApproved and is_decline = $isDeclined and interview_date = '$todayDate' and vacancy_id = $vacancyId;";
            $resultListOfShortlistedInterViewCandidates = mysqli_query($this->con, $queryListOfShortlistedInterViewCandidates);
            while ($row = mysqli_fetch_array($resultListOfShortlistedInterViewCandidates)) {
                $vacancyShortlistedId = intval($row['vacancy_shortlisted_id']);
                $vacancyReplyId = intval($row['vacancy_reply_id']);
                $interviewTime = $row['interview_time'];
                $interviewDateTime = date('Y-m-d H:i:s', strtotime("$todayDate $interviewTime"));
                $interviewDateTime = strtotime($interviewDateTime);

                $interviewReminderNotification = intval($row['interview_reminder_notification']);
                if ($interviewReminderNotification > 0) {
                    if ($timeCurrent >= $interviewDateTime) {
                        $isInterview = 0;
                        $vacancy->setIsInterviewFromVacancyShortlistedId($isInterview, $vacancyShortlistedId);
                        $vacancy->setInterviewNumberFromVacancyShortlistedId($vacancyShortlistedId);
                    }
                } else {
                    if ($timePostHour >= $interviewDateTime) {
                        $newInterviewReminderNotification = 1;
                        if ($vacancy->setInterviewReminderNotificationFromVacancyShortlistedId($newInterviewReminderNotification, $vacancyShortlistedId)) {
                            $vacancy->notifyVacancyCreatorOfInterviewInOneHour($vacancyId, $vacancyReplyId,
                                $vacancyTitle, $vacancyType);

                            $vacancy->notifyVacancyCandidateOfInterviewInOneHour($vacancyId, $vacancyReplyId,
                                $subjectId, $vacancyTitle, $vacancyType);
                        }
                    }
                }
            }

            $newInterviewReminderNotification = 1;
            $isInterview = 0;
            $postInterviewNotification = 0;
            $queryListOfPostInterviewCandidates = "select vacancy_shortlisted_id, vacancy_reply_id, interview_time, post_interview_notification 
            from vacancy_shortlisted where is_deleted = $isDeleted and interview_reminder_notification = $newInterviewReminderNotification 
            and is_interview = $isInterview and post_interview_notification = $postInterviewNotification and vacancy_id = $vacancyId 
            and interview_date = '$todayDate';";
            $resultListOfPostInterviewCandidates = mysqli_query($this->con, $queryListOfPostInterviewCandidates);
            while ($row = mysqli_fetch_array($resultListOfPostInterviewCandidates)) {
                $vacancyShortlistedId = intval($row['vacancy_shortlisted_id']);
                $vacancyReplyId = intval($row['vacancy_reply_id']);
                $interviewTime = $row['interview_time'];
                $interviewDateTime = date('Y-m-d H:i:s', strtotime("$todayDate $interviewTime"));

                $interviewDateTime = new DateTime($interviewDateTime);
                $interviewDateTime->modify('+ 60 minutes');
                $interviewDateTime = $interviewDateTime->format('Y-m-d H:i:s.u');
                $interviewDateTime = strtotime($interviewDateTime);

                $postInterviewNotification = intval($row['post_interview_notification']);
                if ($postInterviewNotification > 0) {
                    /*Do nothing*/
                } else {
                    if ($timeCurrent >= $interviewDateTime) {
                        $newPostInterviewNotification = 1;
                        if ($vacancy->setPostInterviewNotificationNotificationFromVacancyShortlistedId($newPostInterviewNotification, $vacancyShortlistedId)) {
                            /*Notify creator*/
                            $vacancy->notifyVacancyCreatorOfPostInterview($vacancyId, $vacancyReplyId, $vacancyType);
                        }
                    }
                }
            }
        }

        $isDeleted = 0;
        $isLive = 0;
        $queryListOfGuestTeacherReviews = "select guest_teacher_review_id, vacancy_id, teacher_user_id from guest_teacher_reviews 
        where is_deleted = $isDeleted and is_live = $isLive and date_live >= '$timeRightNow';";
        $resultListOfGuestTeacherReviews = mysqli_query($this->con, $queryListOfGuestTeacherReviews);
        while ($row = mysqli_fetch_array($resultListOfGuestTeacherReviews)) {
            $guestTeacherReviewId = intval($row['guest_teacher_review_id']);
            $vacancyId = intval($row['vacancy_id']);
            $userId = intval($row['teacher_user_id']);
            $newIsLive = 1;
            if ($vacancy->setIsLiveFromGuestTeacherReviewId($newIsLive, $guestTeacherReviewId)) {
                $vacancy->notifyVacancyCreatorOfTeacherReview($vacancyId, $userId);
            }
        }

        return true;
    }

    private function notifyGuestTeachersOfOpening($vacancyType, $vacancyTitle, $vacancyCourseId,
                                                  $vacancyCourseYearId, $vacancySubjectId,
                                                  $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                                  $vacancyExpMinimum, $vacancyExpMaximum, $vacancyNumberOfHours,
                                                  $vacancyStartTime, $vacancyEndTime, $vacancyLat,
                                                  $vacancyLan, $schoolId, $userId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $subject = new subject();
        $course = new course();

        $typeId = "new_vacancy";
        $userIsPrime = false;
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

        $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

        $vacancyModdedStartTime = new DateTime($vacancyStartTime);
        $vacancyModdedStartTime = $vacancyModdedStartTime->format('g i A');

        $vacancyModdedEndTime = new DateTime($vacancyEndTime);
        $vacancyModdedEndTime = $vacancyModdedEndTime->format('g i A');

        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $hasImage = $school->getPrimeSchoolHasImage($schoolId);

                $contentTitle = "A new job opening for the subject of " . $subjectTitle . " has been listed near you  - New vacancy";
                $contentText = "Aya verified school ' " . $schoolTitle . " '' has listed this opening";

                $lines = array();
                $lines[0] = "Title - " . $vacancyTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Posted by school - " . $schoolTitle;
                $lines[3] = "Salary range - " . $vacancySalaryPerLectureMinimum . "Rs to " . $vacancySalaryPerLectureMaximum . "Rs";
                $lines[4] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
                $lines[5] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
                $lines[6] = "Number of hours - " . $vacancyNumberOfHours;
                $lines[7] = "Type - Aya verified school";
                $lines[8] = "Course - " . $courseTitle;
                $lines[9] = "Course Year - " . $courseYearTitle;

                if ($hasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $queryListOfGuestTeachers = "SELECT
                *, (
                6371 * acos (
                cos ( radians($vacancyLat) )
                * cos( radians( home_lat ) )
                * cos( radians( home_lan ) - radians($vacancyLan) )
                + sin ( radians($vacancyLat) )
                * sin( radians( home_lat ) )
                )
                ) AS distance
                FROM job_profile
                HAVING distance < 50 
                ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfGuestTeachers = mysqli_query($this->con, $queryListOfGuestTeachers);
                while ($row = mysqli_fetch_array($resultListOfGuestTeachers)) {
                    $jobProfileId = intval($row['job_profile_id']);
                    $guestTeacherUserId = intval($row['user_id']);
                    if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $guestTeacherUserId, $userIsPrime,
                            $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
                    }
                }
            }
                break;
            case "prime_student": {
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

                $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

                $schoolTitle = "";

                $contentTitle = "A new job opening for the subject of " . $subjectTitle . " has been listed near you  - New vacancy";
                $contentText = "An aya verified student ' " . $userName . " ' has listed this opening";

                $lines = array();
                $lines[0] = "Title - " . $vacancyTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Posted by student - " . $userName;
                $lines[3] = "Salary range - " . $vacancySalaryPerLectureMinimum . "Rs to " . $vacancySalaryPerLectureMaximum . "Rs";
                $lines[4] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
                $lines[5] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
                $lines[6] = "Number of hours - " . $vacancyNumberOfHours;
                $lines[7] = "Type - Aya verified student";
                $lines[8] = "Course - " . $courseTitle;
                $lines[9] = "Course Year - " . $courseYearTitle;

                if ($hasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $queryListOfGuestTeachers = "SELECT
                *, (
                6371 * acos (
                cos ( radians($vacancyLat) )
                * cos( radians( home_lat ) )
                * cos( radians( home_lan ) - radians($vacancyLan) )
                + sin ( radians($vacancyLat) )
                * sin( radians( home_lat ) )
                )
                ) AS distance
                FROM job_profile
                HAVING distance < 50 
                ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfGuestTeachers = mysqli_query($this->con, $queryListOfGuestTeachers);
                while ($row = mysqli_fetch_array($resultListOfGuestTeachers)) {
                    $jobProfileId = intval($row['job_profile_id']);
                    $guestTeacherUserId = intval($row['user_id']);
                    if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $guestTeacherUserId, $userIsPrime,
                            $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
                    }
                }
            }
                break;
            case "prime_guardian": {
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

                $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

                $schoolTitle = "";

                $contentTitle = "A new job opening for the subject of " . $subjectTitle . " has been listed near you  - New vacancy";
                $contentText = "An aya verified parent ' " . $userName . " ' has listed this opening";

                $lines = array();
                $lines[0] = "Title - " . $vacancyTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Posted by parent - " . $userName;
                $lines[3] = "Salary range - " . $vacancySalaryPerLectureMinimum . "Rs to " . $vacancySalaryPerLectureMaximum . "Rs";
                $lines[4] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
                $lines[5] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
                $lines[6] = "Number of hours - " . $vacancyNumberOfHours;
                $lines[7] = "Type - Aya verified parent";
                $lines[8] = "Course - " . $courseTitle;
                $lines[9] = "Course Year - " . $courseYearTitle;

                if ($hasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $queryListOfGuestTeachers = "SELECT
                *, (
                6371 * acos (
                cos ( radians($vacancyLat) )
                * cos( radians( home_lat ) )
                * cos( radians( home_lan ) - radians($vacancyLan) )
                + sin ( radians($vacancyLat) )
                * sin( radians( home_lat ) )
                )
                ) AS distance
                FROM job_profile
                HAVING distance < 50 
                ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfGuestTeachers = mysqli_query($this->con, $queryListOfGuestTeachers);
                while ($row = mysqli_fetch_array($resultListOfGuestTeachers)) {
                    $jobProfileId = intval($row['job_profile_id']);
                    $guestTeacherUserId = intval($row['user_id']);
                    if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $guestTeacherUserId, $userIsPrime,
                            $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
                    }
                }
            }
                break;
            case "guest_school": {
                $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);

                $hasImage = $school->getGuestSchoolHasImage($schoolId);

                $contentTitle = "A new job opening for the subject of " . $subjectTitle . " has been listed near you  - New vacancy";
                $contentText = "Aya staff has listed this vacancy on behalf of the school ' " . $schoolTitle . ".";

                $lines = array();
                $lines[0] = "Title - " . $vacancyTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Posted by Aya staff for School - " . $schoolTitle;
                $lines[3] = "Salary range - " . $vacancySalaryPerLectureMinimum . "Rs to " . $vacancySalaryPerLectureMaximum . "Rs";
                $lines[4] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
                $lines[5] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
                $lines[6] = "Number of hours - " . $vacancyNumberOfHours;
                $lines[7] = "Course - " . $courseTitle;
                $lines[8] = "Course Year - " . $courseYearTitle;

                if ($hasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getGuestSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $queryListOfGuestTeachers = "SELECT
                *, (
                6371 * acos (
                cos ( radians($vacancyLat) )
                * cos( radians( home_lat ) )
                * cos( radians( home_lan ) - radians($vacancyLan) )
                + sin ( radians($vacancyLat) )
                * sin( radians( home_lat ) )
                )
                ) AS distance
                FROM job_profile
                HAVING distance < 50 
                ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfGuestTeachers = mysqli_query($this->con, $queryListOfGuestTeachers);
                while ($row = mysqli_fetch_array($resultListOfGuestTeachers)) {
                    $jobProfileId = intval($row['job_profile_id']);
                    $guestTeacherUserId = intval($row['user_id']);
                    if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $guestTeacherUserId, $userIsPrime,
                            $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
                    }
                }
            }
                break;
            case "guest_parent": {
                $userName = $user->getUserNameFromUserId($userId);

                $hasImage = 1;

                $schoolTitle = "";

                $contentTitle = "A new job opening for the subject of " . $subjectTitle . " has been listed near you  - New vacancy";
                $contentText = "A guest user ' " . $userName . " '' has listed this opening";

                $lines = array();
                $lines[0] = "Title - " . $vacancyTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Posted by guest - " . $userName;
                $lines[3] = "Salary range - " . $vacancySalaryPerLectureMinimum . "Rs to " . $vacancySalaryPerLectureMaximum . "Rs";
                $lines[4] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
                $lines[5] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
                $lines[6] = "Number of hours - " . $vacancyNumberOfHours;
                $lines[7] = "Type - Non verified guest";
                $lines[8] = "Course - " . $courseTitle;
                $lines[9] = "Course Year - " . $courseYearTitle;

                if ($hasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $queryListOfGuestTeachers = "SELECT
                *, (
                6371 * acos (
                cos ( radians($vacancyLat) )
                * cos( radians( home_lat ) )
                * cos( radians( home_lan ) - radians($vacancyLan) )
                + sin ( radians($vacancyLat) )
                * sin( radians( home_lat ) )
                )
                ) AS distance
                FROM job_profile
                HAVING distance < 50 
                ORDER BY date_created desc
                LIMIT 0 , 50;";
                $resultListOfGuestTeachers = mysqli_query($this->con, $queryListOfGuestTeachers);
                while ($row = mysqli_fetch_array($resultListOfGuestTeachers)) {
                    $jobProfileId = intval($row['job_profile_id']);
                    $guestTeacherUserId = intval($row['user_id']);
                    if ($userId == $guestTeacherUserId) {
                        /*Do nothing*/
                    } else if ($this->checkIfSubjectExistsNonDeletedInJobProfileUserDetails($vacancySubjectId, $jobProfileId)) {
                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $guestTeacherUserId, $userIsPrime,
                            $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
                    }
                }
            }
                break;
        }

    }

    private function notifyIsDeletedVacancyActiveApplicants($vacancyId, $vacancyTitle)
    {
        $subject = new subject();

        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has been cancelled - Vacancy cancelled";
        $contentText = "The vacancy for the subject " . $subjectTitle . " was cancelled.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_deleted";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $isDeleted = 0;
        $isRejected = 0;
        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where is_deleted = $isDeleted and is_rejected = $isRejected
        and vacancy_id = $vacancyId order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyChangesVacancyActiveApplicants($vacancyId, $vacancyTitle,
                                                          $vacancySalaryPerLectureMinimum, $vacancySalaryPerLectureMaximum,
                                                          $vacancyExpMinimum, $vacancyExpMaximum, $vacancyStartTime,
                                                          $vacancyEndTime, $vacancyNumberOfHours)
    {
        $subject = new subject();
        $course = new course();

        $contentTitle = "Some changes have been made to the vacancy titled ' " . $vacancyTitle . " ' - Vacancy changes";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_changes";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $vacancyCourseId = $this->getCourseIdFromVacancyId($vacancyId);
        $vacancyCourseYearId = $this->getCourseYearIdFromVacancyId($vacancyId);
        $vacancySubjectId = $this->getSubjectIdFromVacancyId($vacancyId);

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($vacancySubjectId);

        $courseTitle = $course->getCourseTitleFromCourseId($vacancyCourseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($vacancyCourseYearId);

        $vacancyModdedStartTime = new DateTime($vacancyStartTime);
        $vacancyModdedStartTime = $vacancyModdedStartTime->format('g i A');

        $vacancyModdedEndTime = new DateTime($vacancyEndTime);
        $vacancyModdedEndTime = $vacancyModdedEndTime->format('g i A');

        $lines = array();
        $lines[0] = "Title - " . $vacancyTitle;
        $lines[1] = "Salary range - " . $vacancySalaryPerLectureMinimum . " ₹ to " . $vacancySalaryPerLectureMaximum . " ₹";
        $lines[2] = "Experience - " . $vacancyExpMinimum . " years to " . $vacancyExpMaximum . " years";
        $lines[3] = "Shift timings - " . $vacancyModdedStartTime . " to " . $vacancyModdedEndTime;
        $lines[4] = "Number of hours - " . $vacancyNumberOfHours;
        $lines[5] = "Course - " . $courseTitle;
        $lines[6] = "Course Year - " . $courseYearTitle;
        $lines[7] = "Subject - " . $subjectTitle;

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $isDeleted = 0;
        $isRejected = 0;
        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where is_deleted = $isDeleted and is_rejected = $isRejected
        and vacancy_id = $vacancyId order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $candidateUserId, $userIsPrime,
                $guestTeacherUserPrimeId, $guestTeacherUserAccountId, $guestTeacherUserSubAccountType);
        }
    }

    private function notifyIsClosedVacancyApplicants($vacancyId, $userSubAccountType)
    {
        $subject = new subject();
        $user = new user();
        $vacancy = new vacancy();

        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (strcasecmp($userAccountType, 'main') == 0) {
            $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' was removed for violating terms and services - Vacancy removed";
            $contentText = "The vacancy was for the subject " . $subjectTitle.". Removed by Aya team";

            $messageHasImage = 0;
            $messageImageLink = "";

            $typeId = "vacancy_closed";
            $userIsPrime = false;
            $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
            if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $schoolId = 0;
            $schoolTitle = "";
            $guestTeacherUserPrimeId = 0;
            $guestTeacherUserAccountId = 0;
            $guestTeacherUserSubAccountType = "Guest";

            $isDeleted = 0;
            $isRejected = 0;
            $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where is_deleted = $isDeleted and is_rejected = $isRejected
            and vacancy_id = $vacancyId order by date_created;";
            $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
            while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
                $candidateUserId = intval($row['candidate_user_id']);
                $vacancy->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $candidateUserId,
                    $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                    $guestTeacherUserSubAccountType);
            }

            $creatorUserId = $vacancy->getUserIdFromVacancyId($vacancyId);
            $vacancy->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $creatorUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        } else {
            $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' is now closed - Vacancy closed";
            $contentText = "The vacancy for the subject " . $subjectTitle . " was filled.";

            $messageHasImage = 0;
            $messageImageLink = "";

            $typeId = "vacancy_closed";
            $userIsPrime = false;
            $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
            if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $schoolId = 0;
            $schoolTitle = "";
            $guestTeacherUserPrimeId = 0;
            $guestTeacherUserAccountId = 0;
            $guestTeacherUserSubAccountType = "Guest";

            $isDeleted = 0;
            $isRejected = 0;
            $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where is_deleted = $isDeleted and is_rejected = $isRejected
            and vacancy_id = $vacancyId order by date_created;";
            $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
            while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
                $candidateUserId = intval($row['candidate_user_id']);
                $vacancy->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $candidateUserId,
                    $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                    $guestTeacherUserSubAccountType);
            }
        }
    }

    private function notifyCandidateOfRejection($vacancyReplyId)
    {
        $subject = new subject();

        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has rejected your job application - Application rejected";
        $contentText = "The vacancy was for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_rejected";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateOfReconsideration($vacancyReplyId)
    {
        $subject = new subject();

        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' is reconsidering your job application - Application reconsidered";
        $contentText = "The vacancy is for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_reconsidered";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateOfShortlisted($vacancyReplyId)
    {
        $subject = new subject();

        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has shortlisted your job application - Application shortlisted";
        $contentText = "The vacancy is for the subject " . $subjectTitle . ". You are now eligible for the interview process.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_shortlisted";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateOfShortlistRemoval($vacancyReplyId)
    {
        $subject = new subject();

        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has unlisted your job application - Application unlisted";
        $contentText = "The vacancy was for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_unlisted";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateIsApprovedForVacancy($vacancyShortlistedId)
    {
        $subject = new subject();

        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "Congratulations ! The vacancy titled ' " . $vacancyTitle . " ' has approved your job application - Application approved";
        $contentText = "The vacancy is for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_approved";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateIsDeclinedForVacancy($vacancyShortlistedId)
    {
        $subject = new subject();

        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has declined your job application - Application declined";
        $contentText = "The vacancy was for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_application_declined";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyCandidateOfInterview($vacancyShortlistedId, $interviewDate, $interviewTime)
    {
        $subject = new subject();

        $vacancyReplyId = $this->getVacancyReplyIdFromVacancyShortlistedId($vacancyShortlistedId);
        $vacancyId = $this->getVacancyIdFromVacancyReplyId($vacancyReplyId);
        $subjectId = $this->getSubjectIdFromVacancyId($vacancyId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $interviewDate = new DateTime($interviewDate);
        $interviewDate = $interviewDate->format('l, F jS Y');

        $interviewTime = new DateTime($interviewTime);
        $interviewTime = $interviewTime->format('g i A');

        $contentTitle = "The vacancy titled ' " . $vacancyTitle . " ' has requested an interview - Interview request";
        $contentText = "Interview date " . $interviewDate . " at " . $interviewTime . ". For location and other details check your vacancy message. 
        The vacancy is for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_interview_request";
        $userIsPrime = false;
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }


        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyVacancyCreatorOfCandidateApplication($vacancyId, $userId)
    {
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $userName = $user->getUserNameFromUserId($userId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        $totalNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);


        $contentTitle = $userName . " has applied to your vacancy titled ' " . $vacancyTitle . " ' - Candidate application";
        $contentText = "Total number of applicants is " . $totalNumberOfApplicants;

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_candidate_application";


        $hasLargeIcon = true;
        $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);

        $highestQualification = $this->getCandidateHighestQualification($userId);
        $experience = $this->getCandidateTeachingExpYears($userId);
        $age = $this->getCandidateAge($userId);
        $lastJob = $this->getCandidateLastJob($userId);
        $bio = $this->getCandidateBio($userId);

        $lines = array();
        $lines[0] = "Name - " . $userName;
        $lines[1] = "Highest qualification - " . $highestQualification;
        $lines[2] = "Experience - " . $experience . " years";
        $lines[3] = "Age - " . $age;
        $lines[4] = "Last job - " . $lastJob;
        $lines[5] = "Bio - " . $bio;

        switch ($vacancyType) {
            case "prime_school": {
                $schoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_student": {
                $createdByUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                $schoolId = $student->getSchoolIdFromStudentId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_guardian": {
                $createdByUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                $schoolId = $guardian->getSchoolIdFromGuardianId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_school": {
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_parent": {
                $schoolId = 0;
                $schoolTitle = "";
                $guestParentUserPrimeId = 0;
                $guestParentUserAccountId = 0;
                $guestParentUserSubAccountType = "Guest";
                $userIsPrime = false;
                $guestParentUserId = $this->getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId);
                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $guestParentUserId,
                    $userIsPrime, $guestParentUserPrimeId, $guestParentUserAccountId,
                    $guestParentUserSubAccountType);
            }
                break;

            default: {
            }
                break;
        }
    }

    private function notifyVacancyCreatorOfCandidateDeclined($vacancyId, $userId)
    {
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $userName = $user->getUserNameFromUserId($userId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        $totalNumberOfApplicants = $this->getNumberOfApplicantsFromVacancyId($vacancyId);


        $contentTitle = $userName . " has taken back application to your vacancy titled ' " . $vacancyTitle . " ' - Candidate application decline";
        $contentText = "Total number of applicants is " . $totalNumberOfApplicants;

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "vacancy_candidate_application";


        $hasLargeIcon = true;
        $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);

        $highestQualification = $this->getCandidateHighestQualification($userId);
        $experience = $this->getCandidateTeachingExpYears($userId);
        $age = $this->getCandidateAge($userId);
        $lastJob = $this->getCandidateLastJob($userId);
        $bio = $this->getCandidateBio($userId);

        $lines = array();
        $lines[0] = "Name - " . $userName;
        $lines[1] = "Highest qualification - " . $highestQualification;
        $lines[2] = "Experience - " . $experience . " years";
        $lines[3] = "Age - " . $age;
        $lines[4] = "Last job - " . $lastJob;
        $lines[5] = "Bio - " . $bio;

        switch ($vacancyType) {
            case "prime_school": {
                $schoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_student": {
                $createdByUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                $schoolId = $student->getSchoolIdFromStudentId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_guardian": {
                $createdByUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                $schoolId = $guardian->getSchoolIdFromGuardianId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_school": {
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_parent": {
                $schoolId = 0;
                $schoolTitle = "";
                $guestParentUserPrimeId = 0;
                $guestParentUserAccountId = 0;
                $guestParentUserSubAccountType = "Guest";
                $userIsPrime = false;
                $guestParentUserId = $this->getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId);
                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $guestParentUserId,
                    $userIsPrime, $guestParentUserPrimeId, $guestParentUserAccountId,
                    $guestParentUserSubAccountType);
            }
                break;
        }
    }

    private function notifyVacancyMessageUsersVacancyChatMessage($vacancyMessageListId, $vacancyMessageUserId,
                                                                 $messageType, $message, $lastMessage, $userId, $isPrime,
                                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $activitySubTag = "vacancy_message_list_id_" . $vacancyMessageListId;
        $vacancyId = $this->getVacancyIdFromVacancyMessageListId($vacancyMessageListId);
        $title = $this->getTitleFromVacancyId($vacancyId);
        $contentTitle = $title . " - New message";
        $contentText = $lastMessage;
        if (strcasecmp($messageType, 'image') == 0) {
            $messageHasImage = 1;
            $messageImageLink = $message;
        } else {
            $messageHasImage = 0;
            $messageImageLink = "";
        }

        if ($isPrime > 0) {
            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
        } else {
            $hasLargeIcon = true;
            $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);
        }

        $muteByUser = 0;
        $isDeleted = 0;
        $queryListOfChatUsers = "select vacancy_message_user_id from vacancy_message_users where vacancy_message_list_id = $vacancyMessageListId 
        and is_deleted = $isDeleted and mute_by_user = $muteByUser order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $currentVacancyMessageUserId = intval($row['vacancy_message_user_id']);
            if ($vacancyMessageUserId == $currentVacancyMessageUserId) {
                /*Do nothing */
            } else {
                $isPrime = $row['is_prime'];
                if ($isPrime > 0) {
                    $vacancyUserPrimeId = $this->getUserPrimeIdFromVacancyMessageUserId($currentVacancyMessageUserId);
                    $vacancyUserAccountId = $this->getUserAccountIdFromVacancyMessageUserId($currentVacancyMessageUserId);
                    $vacancyUserAccountType = $this->getUserSubAccountTypeFromVacancyMessageUserId($currentVacancyMessageUserId);
                    $vacancyUserUserId = $user->getUserIdFromPrimeId($vacancyUserPrimeId);
                    $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($vacancyUserUserId);
                    $schoolId = $user->getSchoolIdFromUserPrimeId($vacancyUserPrimeId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $currentUserIsPrime = true;
                    if ($user->isUserOnline($vacancyUserUserId)) {
                        if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                            /*Do nothing*/
                        } else {
                            $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $vacancyUserUserId,
                                $currentUserIsPrime, $vacancyUserPrimeId, $vacancyUserAccountId, $vacancyUserAccountType);
                        }
                    } else {
                        $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $vacancyUserUserId,
                            $currentUserIsPrime, $vacancyUserPrimeId, $vacancyUserAccountId, $vacancyUserAccountType);
                    }
                } else {
                    $vacancyUserPrimeId = 0;
                    $vacancyUserAccountId = 0;
                    $vacancyUserAccountType = "";
                    $vacancyUserUserId = $this->getUserIdFromVacancyMessageUserId($currentVacancyMessageUserId);
                    $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($vacancyUserUserId);
                    $schoolId = 0;
                    $schoolTitle = "";
                    $currentUserIsPrime = false;
                    if ($user->isUserOnline($vacancyUserUserId)) {
                        if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                            /*Do nothing*/
                        } else {
                            $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $vacancyUserUserId,
                                $currentUserIsPrime, $vacancyUserPrimeId, $vacancyUserAccountId, $vacancyUserAccountType);
                        }
                    } else {
                        $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $vacancyUserUserId,
                            $currentUserIsPrime, $vacancyUserPrimeId, $vacancyUserAccountId, $vacancyUserAccountType);
                    }
                }
            }
        }
    }

    private function notifyVacancyCreatorOfInterviewInOneHour($vacancyId, $vacancyReplyId,
                                                              $vacancyTitle, $vacancyType)
    {
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $userId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
        $userName = $user->getUserNameFromUserId($userId);

        $contentTitle = "Your interview with candidate " . $userName . " will start in the next one hour. For the vacancy ' " . $vacancyTitle . " ' - Pre interview notification";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "pre_interview_notification";

        $hasLargeIcon = true;
        $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);

        $highestQualification = $this->getCandidateHighestQualification($userId);
        $experience = $this->getCandidateTeachingExpYears($userId);
        $age = $this->getCandidateAge($userId);
        $lastJob = $this->getCandidateLastJob($userId);
        $bio = $this->getCandidateBio($userId);

        $lines = array();
        $lines[0] = "Name - " . $userName;
        $lines[1] = "Highest qualification - " . $highestQualification;
        $lines[2] = "Experience - " . $experience . " years";
        $lines[3] = "Age - " . $age;
        $lines[4] = "Last job - " . $lastJob;
        $lines[5] = "Bio - " . $bio;

        switch ($vacancyType) {
            case "prime_school": {
                $schoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_student": {
                $createdByUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                $schoolId = $student->getSchoolIdFromStudentId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_guardian": {
                $createdByUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                $schoolId = $guardian->getSchoolIdFromGuardianId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_school": {
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_parent": {
                $schoolId = 0;
                $schoolTitle = "";
                $guestParentUserPrimeId = 0;
                $guestParentUserAccountId = 0;
                $guestParentUserSubAccountType = "Guest";
                $userIsPrime = false;
                $guestParentUserId = $this->getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId);
                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $guestParentUserId,
                    $userIsPrime, $guestParentUserPrimeId, $guestParentUserAccountId,
                    $guestParentUserSubAccountType);
            }
                break;

            default: {
            }
                break;
        }
    }

    private function notifyVacancyCandidateOfInterviewInOneHour($vacancyId, $vacancyReplyId,
                                                                $subjectId, $vacancyTitle,
                                                                $vacancyType)
    {
        $subject = new subject();

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $contentTitle = "You interview for the vacancy titled ' " . $vacancyTitle . " ' will start in the next one hour - Pre interview notification";
        $contentText = "The vacancy is for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "pre_interview_notification";

        $userIsPrime = false;
        if ($this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = 0;
        $schoolTitle = "";
        $guestTeacherUserPrimeId = 0;
        $guestTeacherUserAccountId = 0;
        $guestTeacherUserSubAccountType = "Guest";

        $queryListOfChatUsers = "select candidate_user_id from vacancy_replies where vacancy_reply_id = $vacancyReplyId;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $candidateUserId = intval($row['candidate_user_id']);
            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $candidateUserId,
                $userIsPrime, $guestTeacherUserPrimeId, $guestTeacherUserAccountId,
                $guestTeacherUserSubAccountType);
        }
    }

    private function notifyVacancyCreatorOfPostInterview($vacancyId, $vacancyReplyId, $vacancyType)
    {
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $userId = $this->getCandidateUserIdFromVacancyReplyId($vacancyReplyId);
        $userName = $user->getUserNameFromUserId($userId);

        $contentTitle = "How was your interview with candidate " . $userName . " ? If your done verifying the candidate, You can leave your verdict or ask for another interview - Post interview notification";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "post_interview_notification";

        $hasLargeIcon = true;
        $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);

        $highestQualification = $this->getCandidateHighestQualification($userId);
        $experience = $this->getCandidateTeachingExpYears($userId);
        $age = $this->getCandidateAge($userId);
        $lastJob = $this->getCandidateLastJob($userId);
        $bio = $this->getCandidateBio($userId);

        $lines = array();
        $lines[0] = "Name - " . $userName;
        $lines[1] = "Highest qualification - " . $highestQualification;
        $lines[2] = "Experience - " . $experience . " years";
        $lines[3] = "Age - " . $age;
        $lines[4] = "Last job - " . $lastJob;
        $lines[5] = "Bio - " . $bio;

        switch ($vacancyType) {
            case "prime_school": {
                $schoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_student": {
                $createdByUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                $schoolId = $student->getSchoolIdFromStudentId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_guardian": {
                $createdByUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                $schoolId = $guardian->getSchoolIdFromGuardianId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_school": {
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_parent": {
                $schoolId = 0;
                $schoolTitle = "";
                $guestParentUserPrimeId = 0;
                $guestParentUserAccountId = 0;
                $guestParentUserSubAccountType = "Guest";
                $userIsPrime = false;
                $guestParentUserId = $this->getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId);
                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $guestParentUserId,
                    $userIsPrime, $guestParentUserPrimeId, $guestParentUserAccountId,
                    $guestParentUserSubAccountType);
            }
                break;

            default: {
            }
                break;
        }
    }

    private function notifyVacancyCreatorOfTeacherReview($vacancyId, $userId)
    {
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $userName = $user->getUserNameFromUserId($userId);
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        $vacancyTitle = $this->getTitleFromVacancyId($vacancyId);

        $contentTitle = "Its been 10 days since you hired candidate " . $userName . " for your vacancy title ' " . $vacancyTitle . " ' we would like know your views about the candidate. Please leave a review when you can - Teacher review";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "guest_teacher_review";

        $hasLargeIcon = true;
        $largeIconLink = $user->getGoogleProfilePicFromUserId($userId);

        $highestQualification = $this->getCandidateHighestQualification($userId);
        $experience = $this->getCandidateTeachingExpYears($userId);
        $age = $this->getCandidateAge($userId);
        $lastJob = $this->getCandidateLastJob($userId);
        $bio = $this->getCandidateBio($userId);

        $lines = array();
        $lines[0] = "Name - " . $userName;
        $lines[1] = "Highest qualification - " . $highestQualification;
        $lines[2] = "Experience - " . $experience . " years";
        $lines[3] = "Age - " . $age;
        $lines[4] = "Last job - " . $lastJob;
        $lines[5] = "Bio - " . $bio;

        switch ($vacancyType) {
            case "prime_school": {
                $schoolId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyPrimeSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_student": {
                $createdByUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                $schoolId = $student->getSchoolIdFromStudentId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "prime_guardian": {
                $createdByUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                $schoolId = $guardian->getSchoolIdFromGuardianId($createdByUserAccountId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsPrime = true;
                $createdByUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($createdByUserAccountId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                $createdByUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($createdByUserAccountId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_school": {
                $userIsPrime = true;
                $createdByUserPrimeId = $this->getVacancyGuestSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserAccountId = $this->getVacancyGuestSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                $createdByUserSubAccountType = $this->getVacancyGuestSchoolCreatedByUserSubAccountTypeFromVacancyId($vacancyId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $createdByUserId,
                    $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
            }
                break;

            case "guest_parent": {
                $schoolId = 0;
                $schoolTitle = "";
                $guestParentUserPrimeId = 0;
                $guestParentUserAccountId = 0;
                $guestParentUserSubAccountType = "Guest";
                $userIsPrime = false;
                $guestParentUserId = $this->getVacancyGuestParentCreatedByUserIdFromVacancyId($vacancyId);

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $lines, $hasLargeIcon, $largeIconLink, $guestParentUserId,
                    $userIsPrime, $guestParentUserPrimeId, $guestParentUserAccountId,
                    $guestParentUserSubAccountType);
            }
                break;

            default: {
            }
                break;
        }
    }

    private function sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $messageHasImage, $messageImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Va";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "vacancy";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = ""; // 0 normal .. 1 image .. 2 big text .. 3 InboxStyle

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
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
            $largeIconAbb = "Va";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "vacancy";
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

    private function sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                $hasLargeIcon, $largeIconLink, $messageHasImage,
                                                $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "new_vacancy_message";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Va";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "vacancy";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function getIndividualVacancy($vacancyId, $userId, $isPrime,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT type, title, subject_id,description,stream_id,course_id,course_year_id,
            salary_per_lecture_minimum,salary_per_lecture_maximum,exp_years_min,exp_years_max,start_time,end_time,number_of_hours,vacancy_has_image,
            vacancy_image_link,local_address,is_closed,number_of_applicants,date_closed,
            is_deleted,date_created,date_modified FROM vacancy WHERE vacancy_id = ?;");
            $stmt->bind_param("i", $vacancyId);
            if ($stmt->execute()) {
                $stmt->bind_result($vacancyType, $vacancyTitle, $subjectId, $vacancyDescription, $streamId, $courseId, $courseYearId,
                    $salaryPerLectureMinimum, $salaryPerLectureMaximum, $expYearsMin, $expYearsMax, $startTime, $endTime, $numberOfHours, $vacancyHasImage,
                    $vacancyImageLink, $localAddress, $isClosed, $numberOfApplicants, $dateClosed,
                    $isDeleted, $dateCreated, $dateModified);
                $stmt->fetch();
                $stream = new stream();
                $course = new course();
                $subject = new subject();
                $vacancy = new vacancy();
                $school = new school();

                switch ($vacancyType) {
                    case "prime_school": {
                        $isSchool = 1;
                        $isPrimeSchool = 1;
                        $schoolId = $vacancy->getPrimeSchoolIdFromVacancyId($vacancyId);
                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    }
                        break;

                    case "guest_school": {
                        $isSchool = 1;
                        $isPrimeSchool = 0;
                        $schoolId = $vacancy->getGuestSchoolIdFromVacancyId($vacancyId);
                        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                        $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                        $schoolImageLink = $school->getGuestSchoolImage($schoolId);
                        $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    }
                        break;

                    default: {
                        $isSchool = 0;
                        $isPrimeSchool = 0;
                        $schoolId = 0;
                        $schoolTitle = "";
                        $schoolHasImage = 0;
                        $schoolImageLink = "";
                        $schoolAbb = "";
                    }
                        break;
                }

                $isCreator = $vacancy->isUserCreatorOfTheVacancyFromVacancyId($vacancyId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);

                if ($isCreator > 0) {
                    $hasAppliedToTheVacancy = 0;
                } else {
                    $hasAppliedToTheVacancy = $vacancy->userHasAppliedForVacancyFromVacancyIdAndUserId($vacancyId, $userId);
                    if ($hasAppliedToTheVacancy) {
                        $hasAppliedToTheVacancy = 1;
                    } else {
                        $hasAppliedToTheVacancy = 0;
                    }
                }

                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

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

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $vacancy->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $createdByUserHasImage = $vacancy->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $createdByUserImageLink = $vacancy->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $createdByUserAbb = $vacancy->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);
                $createdByUserSubAccountType = $vacancy->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($vacancyType, $vacancyId);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);
                if ($isClosed > 0) {
                    $dateClosed = getTimeAgo($dateClosed);
                } else {
                    $dateClosed = "";
                }

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('H:i:s');

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('H:i:s');

                if ($localAddress == null) {
                    $localAddress = "";
                }

                $returnArray["1"] = $vacancyId;
                $returnArray["2"] = $vacancyTitle;
                $returnArray["3"] = $vacancyDescription;

                $returnArray["4"] = $isDeleted;

                $returnArray["5"] = $createdByUserName;
                $returnArray["6"] = $createdByUserHasImage;
                $returnArray["7"] = $createdByUserImageLink;
                $returnArray["8"] = $createdByUserAbb;
                $returnArray["9"] = $createdByUserSubAccountType;
                $returnArray["a"] = $dateCreated;
                $returnArray["b"] = $dateModified;

                $returnArray["c"] = $subjectId;
                $returnArray["d"] = $subjectTitle;
                $returnArray["e"] = $subjectAbb;
                $returnArray["f"] = $subjectHasImage;
                $returnArray["g"] = $subjectImageLink;

                $returnArray["h"] = $streamId;
                $returnArray["i"] = $streamTitle;
                $returnArray["j"] = $streamAbb;
                $returnArray["k"] = $streamHasImage;
                $returnArray["l"] = $streamImageLink;

                $returnArray["m"] = $courseId;
                $returnArray["n"] = $courseTitle;
                $returnArray["o"] = $courseAbb;
                $returnArray["p"] = $courseHasImage;
                $returnArray["q"] = $courseImageLink;

                $returnArray["r"] = $courseYearId;
                $returnArray["s"] = $courseYearTitle;
                $returnArray["t"] = $courseYearAbb;
                $returnArray["u"] = $courseYearHasImage;
                $returnArray["v"] = $courseYearImageLink;

                $returnArray["w"] = $hasCourseSem;
                $returnArray["x"] = $courseSemId;
                $returnArray["y"] = $courseSemTitle;
                $returnArray["z"] = $courseSemAbb;
                $returnArray["a1"] = $courseSemHasImage;
                $returnArray["a2"] = $courseSemImageLink;

                $returnArray["a3"] = $hasCourseUnit;
                $returnArray["a4"] = $courseUnitId;
                $returnArray["a5"] = $courseUnitTitle;
                $returnArray["a6"] = $courseUnitAbb;
                $returnArray["a7"] = $courseUnitHasImage;
                $returnArray["a8"] = $courseUnitImageLink;

                $returnArray["a9"] = $salaryPerLectureMinimum;
                $returnArray["b1"] = $salaryPerLectureMaximum;
                $returnArray["b2"] = $expYearsMin;
                $returnArray["b3"] = $expYearsMax;
                $returnArray["b4"] = $startTime;
                $returnArray["b5"] = $endTime;
                $returnArray["b6"] = $numberOfHours;
                $returnArray["b7"] = $localAddress;
                $returnArray["b8"] = $isClosed;
                $returnArray["b9"] = $dateClosed;
                $returnArray["c1"] = $numberOfApplicants;
                $returnArray["c2"] = $vacancyType;

                $returnArray["c3"] = $isSchool;
                $returnArray["c4"] = $isPrimeSchool;
                $returnArray["c5"] = $schoolId;
                $returnArray["c6"] = $schoolTitle;
                $returnArray["c7"] = $schoolHasImage;
                $returnArray["c8"] = $schoolImageLink;
                $returnArray["c9"] = $schoolAbb;

                $returnArray["d1"] = $vacancyHasImage;
                $returnArray["d2"] = $vacancyImageLink;
                $returnArray["d3"] = $isCreator;
                $returnArray["d4"] = $hasAppliedToTheVacancy;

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

    public function updateSubjectGuestTeacher($guestTeacherSubjectId, $exp, $salaryPerLecture)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_teacher_subjects SET exp = ?, salary_per_lecture = ?,date_modified = ? 
            WHERE guest_teacher_subjects.guest_teacher_subject_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("idsi", $exp, $salaryPerLecture, $dateModified, $guestTeacherSubjectId);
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

    public function createJobProfile($highestQualification, $exp, $lastJob, $dateOfBirth, $homeLat, $homeLan, $bio, $userId)
    {
        if ($this->checkIfUserIdExistsInJobProfile($userId)) {
            $jobProfileId = $this->getJobProfileIdFromUserId($userId);
            if ($this->updateJobProfile($jobProfileId, $highestQualification, $exp, $lastJob, $dateOfBirth, $homeLat, $homeLan, $bio)) {
                $response = array(
                    'result' => true,
                    'job_profile_id' => $jobProfileId
                );
                return $response;
            } else {
                $response = array(
                    'result' => false,
                    'job_profile_id' => 0
                );
                return $response;
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO job_profile (has_resume, resume_link, highest_qualification,exp,last_job,         
                date_of_birth, home_lat, home_lan, bio, age, date_created, date_modified,user_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $hasResume = 0;
                $resumeLink = "";
                $from = new DateTime($dateOfBirth);
                $to = new DateTime('today');
                $age = $from->diff($to)->y;

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d H:i:s.u');

                $stmt->bind_param("ississddsissi", $hasResume, $resumeLink, $highestQualification, $exp, $lastJob,
                    $dateOfBirth, $homeLat, $homeLan, $bio, $age, $dateCreated, $dateCreated, $userId);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $jobProfileId = mysqli_insert_id($this->con);
                    $user = new user();

                    $user->setHasJobProfileFromUserId(1, $userId);

                    $stmt->close();
                    $response = array(
                        'result' => true,
                        'job_profile_id' => $jobProfileId
                    );
                    return $response;
                } else {
                    //echo "Error: %s.\n".$stmt->error;
                    $stmt->close();
                    $response = array(
                        'result' => false,
                        'job_profile_id' => 0
                    );
                    return $response;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                $response = array(
                    'result' => false,
                    'job_profile_id' => 0
                );
                return $response;
            }
        }
    }

    public function updateJobProfile($jobProfileId, $highestQualification, $exp, $lastJob, $dateOfBirth, $homeLat, $homeLan, $bio)
    {
        try {
            $stmt = $this->con->prepare("UPDATE job_profile SET highest_qualification = ?, exp = ?, last_job = ?,
            date_of_birth = ?,home_lat = ?,home_lan = ?, bio = ?,date_modified = ? WHERE job_profile.job_profile_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sissddssi", $highestQualification, $exp, $lastJob, $dateOfBirth, $homeLat,
                $homeLan, $bio, $dateModified, $jobProfileId);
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

    public function hasResume($userId)
    {
        if ($this->checkIfUserIdExistsInJobProfile($userId)) {
            $jobProfileId = $this->getJobProfileIdFromUserId($userId);
            $hasResume = $this->getHasResumeFromJobProfileId($jobProfileId);
            if ($hasResume > 0) {
                $resumeLink = $this->getResumeLinkFromJobProfileId($jobProfileId);
            } else {
                $resumeLink = "";
            }

        } else {
            $hasResume = 0;
            $jobProfileId = 0;
            $resumeLink = "";
        }

        $response = array(
            '1' => $hasResume,
            '2' => $jobProfileId,
            '3' => $resumeLink
        );

        return $response;
    }

    public function resumeLink($jobProfileId, $resumeLink)
    {
        try {
            $stmt = $this->con->prepare("UPDATE job_profile SET resume_link = ?, date_modified = ?, has_resume = ? 
            WHERE job_profile.job_profile_id = ?;");
            $dateModified = getServerTimeComplete();
            $hasResume = 1;
            $stmt->bind_param("ssii", $resumeLink, $dateModified, $hasResume, $jobProfileId);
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

    public function getHasResumeFromJobProfileId($jobProfileId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_resume FROM job_profile WHERE job_profile_id = ?;");
            $stmt->bind_param("i", $jobProfileId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasResume);
                $stmt->fetch();
                $stmt->close();
                return $hasResume;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getResumeLinkFromJobProfileId($jobProfileId)
    {
        try {
            $stmt = $this->con->prepare("SELECT resume_link FROM job_profile WHERE job_profile_id = ?;");
            $stmt->bind_param("i", $jobProfileId);
            if ($stmt->execute()) {
                $stmt->bind_result($resumeLink);
                $stmt->fetch();
                $stmt->close();
                return $resumeLink;
            } else {
                $stmt->close();
                return "";
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return "";
        }
    }

    public function getIndividualJobProfile($jobProfileId)
    {
        try {
            $queryListOfStreams = "SELECT job_profile_id, has_resume, resume_link, highest_qualification, exp, last_job,
            date_of_birth, home_lat, home_lan, bio, date_created, date_modified FROM job_profile where job_profile_id = $jobProfileId;";
            $responseListOfStreams = array();
            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $jobProfileId = intval($row['job_profile_id']);
                $hasResume = intval($row['has_resume']);
                $resumeLink = $row['resume_link'];
                $highestQualification = $row['highest_qualification'];
                $exp = $row['exp'];
                $lastJob = $row['last_job'];
                $dateOfBirth = $row['date_of_birth'];

                $homeLat = $row['home_lat'];
                $homeLan = $row['home_lan'];
                $bio = $row['bio'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $from = new DateTime($dateOfBirth);
                $to = new DateTime('today');
                $age = $from->diff($to)->y;

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('d-m-Y');


                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfStreams = array(
                    '1' => $jobProfileId,
                    '2' => $hasResume,
                    '3' => $resumeLink,
                    '4' => $highestQualification,
                    '5' => $exp,
                    '6' => $lastJob,
                    '7' => $dateOfBirth,
                    '8' => $homeLat,
                    '9' => $homeLan,
                    'a' => $bio,
                    'b' => $age,
                    'c' => $dateCreated,
                    'd' => $dateModified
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

    public function getIndividualGuestTeacherSubject($guestTeacherSubjectId)
    {
        try {
            $subject = new subject();
            $course = new course();
            $stream = new stream();

            $queryGuestTeacherSubject = "SELECT guest_teacher_subject_id, subject_id, exp, salary_per_lecture, is_deleted
            FROM guest_teacher_subjects where guest_teacher_subject_id = $guestTeacherSubjectId;";
            $responseGuestTeacherSubject = array();
            $resultGuestTeacherSubject = mysqli_query($this->con, $queryGuestTeacherSubject);
            while ($row = mysqli_fetch_array($resultGuestTeacherSubject)) {
                $guestTeacherSubjectId = intval($row['guest_teacher_subject_id']);
                $subjectId = $row['subject_id'];
                $exp = $row['exp'];
                $salaryPerLecture = $row['salary_per_lecture'];
                $isDeleted = $row['is_deleted'];
                $isDeleted = intval($isDeleted);
                $subjectId = intval($subjectId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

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

                $responseGuestTeacherSubject = array(
                    '1' => $guestTeacherSubjectId,
                    '2' => $exp,
                    '3' => $salaryPerLecture,
                    '4' => $isDeleted,

                    '5' => $subjectId,
                    '6' => $subjectTitle,
                    '7' => $subjectAbb,
                    '8' => $subjectHasImage,
                    '9' => $subjectImageLink,

                    'a' => $streamId,
                    'b' => $streamTitle,
                    'c' => $streamAbb,
                    'd' => $streamHasImage,
                    'e' => $streamImageLink,

                    'f' => $courseId,
                    'g' => $courseTitle,
                    'h' => $courseAbb,
                    'i' => $courseHasImage,
                    'j' => $courseImageLink,

                    'k' => $courseYearId,
                    'l' => $courseYearTitle,
                    'm' => $courseYearAbb,
                    'n' => $courseYearHasImage,
                    'o' => $courseYearImageLink,

                    'p' => $hasCourseSem,
                    'q' => $courseSemId,
                    'r' => $courseSemTitle,
                    's' => $courseSemAbb,
                    't' => $courseSemHasImage,
                    'u' => $courseSemImageLink,

                    'v' => $hasCourseUnit,
                    'w' => $courseUnitId,
                    'x' => $courseUnitTitle,
                    'y' => $courseUnitAbb,
                    'z' => $courseUnitHasImage,
                    'a1' => $courseUnitImageLink
                );
            }

            if (isset($responseGuestTeacherSubject)) {
                return $responseGuestTeacherSubject;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestTeacherReviews($userId)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $reviewLeft = 1;
            $subject = new subject();

            $queryListOfCandidateReviews = "select title, description, guest_teacher_review_id, vacancy_id, review, 
            subject_id, date_modified from guest_teacher_reviews where teacher_user_id = $userId 
            and is_deleted = $isDeleted and is_live = $isLive and review_left=$reviewLeft order by date_modified desc;";
            $resultListOfCandidateReviews = mysqli_query($this->con, $queryListOfCandidateReviews);
            $responseListOfCandidateReviews = array();
            while ($row = mysqli_fetch_array($resultListOfCandidateReviews)) {
                $guestTeacherReviewTitle = $row['title'];
                $guestTeacherReviewDescription = $row['description'];
                $guestTeacherReviewId = intval($row['guest_teacher_review_id']);
                $reviewVacancyId = intval($row['vacancy_id']);
                $review = $row['review'];
                $subjectId = intval($row['subject_id']);
                $guestTeacherReviewDate = getTimeAgo($row['date_modified']);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $reviewVacancyType = $this->getVacancyTypeFromVacancyId($reviewVacancyId);

                $guestTeacherReviewLeftByUserName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewLeftByUserHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewUserImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewUserAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                $guestTeacherReviewUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);

                array_push($responseListOfCandidateReviews, array(
                    '1' => $guestTeacherReviewId,
                    '2' => $guestTeacherReviewTitle,
                    '3' => $review,
                    '4' => $guestTeacherReviewDescription,
                    '5' => $guestTeacherReviewLeftByUserName,
                    '6' => $guestTeacherReviewLeftByUserHasImage,
                    '7' => $guestTeacherReviewUserImageLink,
                    '8' => $guestTeacherReviewUserAbb,
                    '9' => $guestTeacherReviewUserSubAccountType,
                    'a' => $guestTeacherReviewDate,
                    'b' => $subjectTitle
                ));
            }

            if (isset($responseListOfCandidateReviews)) {
                return $responseListOfCandidateReviews;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualGuestTeacherReview($guestTeacherReviewId)
    {
        try {
            $subject = new subject();
            $queryListOfCandidateReviews = "select is_live, guest_teacher_review_id, is_deleted, vacancy_id, review, subject_id, 
            date_created, date_modified, title, description from guest_teacher_reviews where guest_teacher_review_id = $guestTeacherReviewId 
            order by date_modified desc;";
            $resultListOfCandidateReviews = mysqli_query($this->con, $queryListOfCandidateReviews);
            $responseListOfCandidateReviews = array();
            while ($row = mysqli_fetch_array($resultListOfCandidateReviews)) {
                $isLive = intval($row['is_live']);
                if ($isLive > 0) {
                    $guestTeacherReviewId = $row['guest_teacher_review_id'];
                    $isDeleted = intval($row['is_deleted']);
                    $reviewVacancyId = intval($row['vacancy_id']);
                    $review = $row['review'];
                    $subjectId = intval($row['subject_id']);
                    $dateCreated = $row['date_created'];
                    $dateModified = getTimeAgo($row['date_modified']);
                    $guestTeacherReviewTitle = $row['title'];
                    $guestTeacherReviewDescription = $row['description'];

                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                    $reviewVacancyType = $this->getVacancyTypeFromVacancyId($reviewVacancyId);

                    $dateCreated = new DateTime($dateCreated);
                    $dateCreated = $dateCreated->format('g:i a, jS F l');

                    $guestTeacherReviewLeftByUserName = $this->getVacancyCreatedByNameFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                    $guestTeacherReviewLeftByUserHasImage = $this->getVacancyCreatedByHasImageFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                    $guestTeacherReviewUserImageLink = $this->getVacancyCreatedByImageLinkFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                    $guestTeacherReviewUserAbb = $this->getVacancyCreatedByAbbFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);
                    $guestTeacherReviewUserSubAccountType = $this->getVacancyCreatedByUserSubAccountTypeFromVacancyTypeAndVacancyId($reviewVacancyType, $reviewVacancyId);

                    $responseListOfCandidateReviews = array(
                        '1' => $guestTeacherReviewId,
                        '2' => $guestTeacherReviewTitle,
                        '3' => $guestTeacherReviewDescription,

                        '4' => $subjectTitle,
                        '5' => $subjectAbb,
                        '6' => $subjectHasImage,
                        '7' => $subjectImageLink,

                        '8' => $review,
                        '9' => $isDeleted,

                        'a' => $guestTeacherReviewLeftByUserName,
                        'b' => $guestTeacherReviewLeftByUserHasImage,
                        'c' => $guestTeacherReviewUserImageLink,
                        'd' => $guestTeacherReviewUserAbb,
                        'e' => $guestTeacherReviewUserSubAccountType,
                        'f' => $dateCreated,
                        'g' => $dateModified
                    );
                }
            }

            if (isset($responseListOfCandidateReviews)) {
                return $responseListOfCandidateReviews;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function isUserCreatorOfTheVacancyFromVacancyId($vacancyId, $userId, $isPrime,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $student = new student();
        $guardian = new guardian();
        $user = new user();
        $vacancyType = $this->getVacancyTypeFromVacancyId($vacancyId);
        switch (strtolower($vacancyType)) {
            case "prime_school": {
                $vacancyUserSubAccountType = "SchoolAdmin";
            }
                break;

            case "prime_student": {
                $studentId = $this->getStudentIdFromVacancyId($vacancyId);
                $vacancyUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            }
                break;

            case "prime_guardian": {
                $guardianId = $this->getGuardianIdFromVacancyId($vacancyId);

                $vacancyUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianId);
            }
                break;

            case "guest_school": {
                $vacancyUserSubAccountType = "Main";
            }
                break;

            case "guest_parent": {
                $vacancyUserSubAccountType = "Guest";
            }
                break;

            default: {
                $vacancyUserSubAccountType = "Guest";
            }
                break;
        }

        if (strcasecmp($userSubAccountType, $vacancyUserSubAccountType) == 0) {
            switch (strtolower($vacancyType)) {
                case "prime_school": {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                    $vacancyUserPrimeId = $this->getPrimeSchoolIdFromVacancyId($vacancyId);
                    $vacancySchoolId = $user->getSchoolIdFromUserPrimeId($vacancyUserPrimeId);
                    $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                    if ($schoolId == $vacancySchoolId) {
                        return 1;
                    } else {
                        return 0;
                    }
                }
                    break;

                case "prime_student": {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                }
                    break;

                case "prime_guardian": {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                }
                    break;

                case "guest_school": {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                }
                    break;

                case "guest_parent": {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                }
                    break;

                default: {
                    $vacancyUserId = $this->getUserIdFromVacancyId($vacancyId);
                }
                    break;
            }

            if ($vacancyUserId == $userId) {
                switch (strtolower($vacancyType)) {
                    case "prime_school": {
                        $vacancyIsPrime = 1;
                    }
                        break;

                    case "prime_student": {
                        $vacancyIsPrime = 1;
                    }
                        break;

                    case "prime_guardian": {
                        $vacancyIsPrime = 1;
                    }
                        break;

                    case "guest_school": {
                        $vacancyIsPrime = 1;
                    }
                        break;

                    case "guest_parent": {
                        $vacancyIsPrime = 0;
                    }
                        break;

                    default: {
                        $vacancyIsPrime = 0;
                    }
                        break;
                }

                if (is_bool($isPrime)) {
                    if ($isPrime) {
                        $isPrime = 1;
                    } else {
                        $isPrime = 0;
                    }
                }

                if ($vacancyIsPrime == $isPrime) {
                    switch (strtolower($vacancyType)) {
                        case "prime_school": {
                            $vacancyUserAccountId = $this->getVacancyPrimeSchoolCreatedByUserAccountIdFromVacancyId($vacancyId);
                        }
                            break;

                        case "prime_student": {
                            $vacancyUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                        }
                            break;

                        case "prime_guardian": {
                            $vacancyUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                        }
                            break;

                        case "guest_school": {
                            $vacancyUserSubAccountType = "Main";
                            if (strcasecmp($userSubAccountType, $vacancyUserSubAccountType) == 0) {
                                return 1;
                            } else {
                                return 0;
                            }
                        }
                            break;

                        case "guest_parent": {
                            return 1;
                        }
                            break;

                        default: {
                            return 1;
                        }
                            break;
                    }

                    if ($vacancyUserAccountId == $userAccountId) {
                        switch (strtolower($vacancyType)) {
                            case "prime_school": {
                                $vacancyUserPrimeId = $this->getVacancyPrimeSchoolCreatedByUserPrimeIdFromVacancyId($vacancyId);
                            }
                                break;

                            case "prime_student": {
                                $vacancyUserAccountId = $this->getStudentIdFromVacancyId($vacancyId);
                                $vacancyUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($vacancyUserAccountId);
                            }
                                break;

                            case "prime_guardian": {
                                $vacancyUserAccountId = $this->getGuardianIdFromVacancyId($vacancyId);
                                $vacancyUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($vacancyUserAccountId);
                            }
                                break;

                            default: {
                                return 0;
                            }
                                break;
                        }
                        if ($vacancyUserPrimeId == $userPrimeId) {
                            return 1;
                        } else {
                            return 0;
                        }
                    } else {
                        return 0;
                    }
                } else {
                    return 0;
                }
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }

    private function setIsDeletedFromVacancyMessageListId($isDeleted, $vacancyMessageListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE vacancy_messages_list SET is_deleted = ?,date_modified = ? 
            WHERE vacancy_messages_list.vacancy_message_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $vacancyMessageListId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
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
}


