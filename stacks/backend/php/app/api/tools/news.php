<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class news
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'student.php';
        require_once 'division.php';
        require_once 'school.php';
        require_once 'classTeacher.php';
        require_once 'teacher.php';
        require_once 'classes.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createNewsArticle($schoolId, $room, $articleHeadline,
                                      $articleHeadlineImageLink, $userAccountId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO news (student_id, school_class_id, school_div_id, school_id, 
            is_deleted, is_published,room,article_headline,article_headline_image_link,
            is_reviewed,review_message,review_left_by_authoriser_id,is_submitted,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $student = new student();
            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
            $schoolDivId = $student->getDivIdFromStudentId($userAccountId);

            $isDeleted = 0;
            $isPublished = 0;
            $isReviewed = 0;
            $reviewMessage = "";
            $reviewLeftByAuthoriserId = 0;
            $isSubmitted = 0;

            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiisssisiiss",
                $userAccountId, $schoolClassId, $schoolDivId, $schoolId,
                $isDeleted, $isPublished, $room, $articleHeadline, $articleHeadlineImageLink,
                $isReviewed, $reviewMessage, $reviewLeftByAuthoriserId, $isSubmitted,
                $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $newsId = mysqli_insert_id($this->con);
                $stmt->close();
                return $newsId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateNewsArticle($newsId, $isDeleted, $articleHeadline,
                                      $articleHeadlineImageLink)
    {
        try {
            if ($this->getIsSubmittedFromNewsId($newsId) > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    $stmt = $this->con->prepare("UPDATE news SET is_deleted  = ?, article_headline  = ?,article_headline_image_link  = ?,
                    is_reviewed = ?,review_message = ?,review_left_by_authoriser_id = ?,date_modified = ? WHERE news.news_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReviewed = 0;
                    $reviewMessage = "";
                    $reviewLeftByAuthoriserId = 0;
                    $stmt->bind_param("issisisi", $isDeleted, $articleHeadline, $articleHeadlineImageLink, $isReviewed, $reviewMessage,
                        $reviewLeftByAuthoriserId, $dateModified, $newsId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else if ($this->getIsPublishedFromNewsId($newsId) > 0) {
                    return false;
                } else {
                    $stmt = $this->con->prepare("UPDATE news SET is_deleted  = ?, article_headline  = ?,article_headline_image_link  = ?,
                    is_reviewed = ?,review_message = ?,review_left_by_authoriser_id = ?,date_modified = ? WHERE news.news_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReviewed = 0;
                    $reviewMessage = "";
                    $reviewLeftByAuthoriserId = 0;
                    $stmt->bind_param("issisisi", $isDeleted, $articleHeadline, $articleHeadlineImageLink, $isReviewed, $reviewMessage,
                        $reviewLeftByAuthoriserId, $dateModified, $newsId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function submitNewsArticle($newsId, $schoolId, $userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {
        $news = new news();
        if ($news->getIsDeletedFromNewsId($newsId) > 0) {
            return false;
        } else {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if (strcasecmp($userAccountType, 'student') == 0) {
                $studentId = $news->getStudentIdFromNewsId($newsId);
                if ($studentId == $userAccountId) {
                    if ($news->getIsSubmittedFromNewsId($newsId) > 0) {
                        /*Do nothing*/
                        return false;
                    } else {
                        $isSubmitted = 1;
                        if ($news->setIsSubmittedFromNewsId($isSubmitted, $newsId)) {
                            $news->setIsReviewedFromNewsId(0, $newsId);
                            $student = new student();
                            $division = new division();
                            $school = new school();

                            $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $articleHeadline = $news->getArticleHeadlineFromNewsId($newsId);
                            $articleHeadlineImageLink = $news->getArticleHeadlineImageLinkFromNewsId($newsId);
                            $news->removeNewsPagesFlags($newsId);

                            if ($division->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId) > 0) {
                                if ($division->getDivisionMonitorSelectedFromSchoolDivId($schoolDivId) > 0) {
                                    $isDeleted = 0;
                                    $queryListOfDivisionMonitors = "select student_id from division_monitor where is_deleted = $isDeleted 
                                    and school_id = $schoolId and school_div_id = $schoolDivId;";
                                    $resultListOfDivisionMonitors = mysqli_query($this->con, $queryListOfDivisionMonitors);
                                    while ($row = mysqli_fetch_array($resultListOfDivisionMonitors)) {
                                        $studentId = $row['student_id'];
                                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                        $news->notifyDivisionMonitorsOfNewNewsArticle($schoolId, $schoolTitle, $articleHeadline,
                                            $articleHeadlineImageLink, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $studentId, $studentUserPrimeId, $studentUserSubAccountType);
                                    }
                                }
                            }

                            if ($division->getClassTeacherSelectedFromSchoolDivId($schoolDivId) > 0) {
                                $classTeacher = new classTeacher();
                                $teacher = new teacher();
                                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                                $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                                $news->notifyClassTeacherOfNewNewsArticle($schoolId, $schoolTitle, $articleHeadline,
                                    $articleHeadlineImageLink, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                            }

                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function getNewsPublishedIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_published_id FROM news_published WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsPublishedId);
                $stmt->fetch();
                $stmt->close();
                return $newsPublishedId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLikeCountFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT like_count FROM news_published WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getCommentCountFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT comment_count FROM news_published WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($commentCount);
                $stmt->fetch();
                $stmt->close();
                return $commentCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function getNewsLanFromNewsPublishedId($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_lan FROM news_published WHERE news_published_id = ?;");
            $stmt->bind_param("i", $newsPublishedId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsLan);
                $stmt->fetch();
                $stmt->close();
                return $newsLan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNewsLatFromNewsPublishedId($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_lat FROM news_published WHERE news_published_id = ?;");
            $stmt->bind_param("i", $newsPublishedId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsLat);
                $stmt->fetch();
                $stmt->close();
                return $newsLat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNewsIdFromNewsPublishedId($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_id FROM news_published WHERE news_published_id = ?;");
            $stmt->bind_param("i", $newsPublishedId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsId);
                $stmt->fetch();
                $stmt->close();
                return $newsId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNewsIdFromNewsPageId($newsPageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_id FROM news_pages WHERE news_page_id = ?;");
            $stmt->bind_param("i", $newsPageId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsId);
                $stmt->fetch();
                $stmt->close();
                return $newsId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getSchoolClassIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getSchoolDivisionIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivisionId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivisionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getIsPublishedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_published FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPublished);
                $stmt->fetch();
                $stmt->close();
                return $isPublished;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getRoomFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getArticleHeadlineFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT article_headline FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($articleHeadline);
                $stmt->fetch();
                $stmt->close();
                return $articleHeadline;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getArticleHeadlineImageLinkFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT article_headline_image_link FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($articleHeadlineImageLink);
                $stmt->fetch();
                $stmt->close();
                return $articleHeadlineImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsReviewedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_reviewed FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($isReviewed);
                $stmt->fetch();
                $stmt->close();
                return $isReviewed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getReviewMessageFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT review_message FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($reviewMessage);
                $stmt->fetch();
                $stmt->close();
                return $reviewMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getReviewLeftByAuthoriserIdFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT review_left_by_authoriser_id FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($reviewLeftByAuthoriserId);
                $stmt->fetch();
                $stmt->close();
                return $reviewLeftByAuthoriserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsSubmittedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_submitted FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
            if ($stmt->execute()) {
                $stmt->bind_result($isSubmitted);
                $stmt->fetch();
                $stmt->close();
                return $isSubmitted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDatePublishedFromNewsPublishedId($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM news_published WHERE news_published_id = ?;");
            $stmt->bind_param("i", $newsPublishedId);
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

    public function getDateCreatedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    public function getDateModifiedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM news WHERE news_id = ?;");
            $stmt->bind_param("i", $newsId);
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

    private function getIsDeletedFromNewsId($newsId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM news WHERE news_id = ?");
            $stmt->bind_param("i", $newsId);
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

    private function getIsMuteFromNewsCommentUserId($newsCommentUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_mute FROM news_comments_users WHERE news_comments_user_id = ?;");
            $stmt->bind_param("i", $newsCommentUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isMute);
                $stmt->fetch();
                $stmt->close();
                return $isMute;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function setIsSubmittedFromNewsId($isSubmitted, $newsId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news SET is_submitted = ?, date_modified = ? 
            WHERE news.news_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isSubmitted, $dateModified, $newsId);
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

    private function setIsReviewedFromNewsId($isReviewed, $newsId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news SET is_reviewed = ?, date_modified = ? 
            WHERE news.news_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isReviewed, $dateModified, $newsId);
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

    private function getNewsFavoriteIdFromNewsPublishedIdAndUserPrimeId($newsPublishedId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_favorite_id FROM news_favorites WHERE news_published_id = ? AND user_prime_id = ?;");
            $stmt->bind_param("ii", $newsPublishedId, $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsFavoriteId);
                $stmt->fetch();
                $stmt->close();
                return $newsFavoriteId;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getIsDeletedFromNewsFavoriteId($newsFavoriteId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM news_favorites WHERE news_favorite_id = ?;");
            $stmt->bind_param("i", $newsFavoriteId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function setIsDeletedFromNewsFavoriteId($isDeleted, $newsFavoriteId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_favorites SET is_deleted = ?, date_modified = ? 
            WHERE news_favorites.news_favorite_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $newsFavoriteId);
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

    public function listOfSchoolNewsArticles($schoolId, $isPrime, $userId,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $isPublished = 0;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $queryListOfSchoolNewsArticles = "select * from news where is_deleted = $isDeleted and is_published = $isPublished and school_id = $schoolId order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {

                $newsPublishedId = $this->getNewsPublishedIdFromNewsId($row['news_id']);
                $likeCount = $this->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $this->getCommentCountFromNewsId($newsPublishedId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($row['student_id']);
                $studentName = $student->getStudentFullNameFromStudentId($row['student_id']);
                $studentHasImage = $student->getStudentHasImageFromStudentId($row['student_id']);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($row['student_id']);
                $studentAbb = $student->getStudentAbbFromStudentId($row['student_id']);
                $className = $class->getClassNameFromSchoolClassId($row['school_class_id']);
                $divName = $div->getDivisionNameFromSchoolDivisionId($row['school_div_id']);
                $schoolName = $school->getPrimeSchoolTitle($row['school_id']);

                array_push($responseListOfSchoolNewsArticles, array(
                    'news_id' => $row['news_id'],
                    'news_published_id' => $newsPublishedId,
                    'news_article_headline' => $row['article_headline'],
                    'news_article_headline_image_link' => $row['article_headline_image_link'],
                    'news_comment_room' => $row['room'],
                    'news_student_name' => $studentName,
                    'news_student_user_sub_account_type' => $studentUserSubAccountType,
                    'news_student_has_image' => $studentHasImage,
                    'news_student_image_link' => $studentImageLink,
                    'news_student_abb' => $studentAbb,
                    'news_school_name' => $schoolName,
                    'news_class_name' => $className,
                    'news_division_name' => $divName,
                    'news_like_count' => $likeCount,
                    'news_comment_count' => $commentCount,
                    'news_has_para_1' => $row['has_para_1'],
                    'news_has_para_2' => $row['has_para_2'],
                    'news_has_para_3' => $row['has_para_3'],
                    'news_has_para_4' => $row['has_para_4'],
                    'news_has_para_5' => $row['has_para_5'],
                    'news_article_para_1' => $row['article_para_1'],
                    'news_article_para_2' => $row['article_para_2'],
                    'news_article_para_3' => $row['article_para_3'],
                    'news_article_para_4' => $row['article_para_4'],
                    'news_article_para_5' => $row['article_para_5'],
                    'news_has_para_1_image' => $row['has_para_1_image'],
                    'news_has_para_2_image' => $row['has_para_2_image'],
                    'news_has_para_3_image' => $row['has_para_3_image'],
                    'news_has_para_4_image' => $row['has_para_4_image'],
                    'news_has_para_5_image' => $row['has_para_5_image'],
                    'news_para_1_image_link' => $row['para_1_image'],
                    'news_para_2_image_link' => $row['para_2_image'],
                    'news_para_3_image_link' => $row['para_3_image'],
                    'news_para_4_image_link' => $row['para_4_image'],
                    'news_para_5_image_link' => $row['para_5_image'],
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualNewsArticle($newsPublishedId)
    {
        try {
            $news = new news();
            $newsId = $news->getNewsIdFromNewsPublishedId($newsPublishedId);
            $responseListOfNewsPages = array();

            $newsHeadLine = $news->getArticleHeadlineFromNewsId($newsId);
            $newsHeadLineImageLink = $news->getArticleHeadlineImageLinkFromNewsId($newsId);

            array_push($responseListOfNewsPages, array(
                '1' => 0,
                '2' => 1,
                '3' => $newsHeadLineImageLink,
                '4' => 1,
                '5' => $newsHeadLine
            ));

            $iterator = 1;
            $queryListOfNewsPages = "SELECT has_image, image_link,
            has_text, text FROM news_pages where news_id = $newsId and is_deleted = 0;";
            $resultListOfNewsPages = mysqli_query($this->con, $queryListOfNewsPages);
            while ($row = mysqli_fetch_array($resultListOfNewsPages)) {
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $hasText = $row['has_text'];
                $text = $row['text'];

                array_push($responseListOfNewsPages, array(
                    '1' => $iterator,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $hasText,
                    '5' => $text
                ));
                $iterator++;
            }

            if (isset($responseListOfNewsPages)) {
                return $responseListOfNewsPages;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfSchoolNewsArticles($schoolId, $isPrime, $userId,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $isPublished = 1;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $user = new user();
            $news = new news();
            $classTeacher = new classTeacher();

            $isReviewed = 0;
            $isSubmitted = 0;
            $headerType = 0;
            $reviewText = 0;

            $responseListOfSchoolNewsArticles = array();
            $queryListOfSchoolNewsArticles = "select news_id, article_headline, article_headline_image_link, room,
            student_id, school_class_id, school_div_id from news where is_deleted = $isDeleted 
            and is_published = $isPublished and school_id = $schoolId order by date_modified desc limit 10;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                $newsId = $row['news_id'];
                $articleHeadline = $row['article_headline'];
                $articleHeadlineImageLink = $row['article_headline_image_link'];
                $room = $row['room'];
                $studentId = $row['student_id'];
                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];

                $newsPublishedId = $news->getNewsPublishedIdFromNewsId($newsId);
                $datePublished = $news->getDatePublishedFromNewsPublishedId($newsPublishedId);

                $datePublishedTag = getTimeAgo($datePublished);

                $likeCount = $news->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $news->getCommentCountFromNewsId($newsPublishedId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentName = $student->getStudentFullNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }


                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $divName = $div->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                if ($isPrime) {
                    $isCreator = $news->isNewsCreator($newsPublishedId, $userAccountId, $userSubAccountType);
                    $hasLiked = $news->hasUserPrimeIdAlreadyLikedNewsArticle($newsPublishedId, $userPrimeId);
                    if ($hasLiked) {
                        $hasLiked = 1;
                    } else {
                        $hasLiked = 0;
                    }

                    $hasCommented = $news->checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($hasCommented) {
                        $hasCommented = 1;
                        $newsCommentUserId = $news->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMute = $news->getIsMuteFromNewsCommentUserId($newsCommentUserId);
                    } else {
                        $hasCommented = 0;
                        $isMute = 0;
                    }

                    $hasFav = $news->checkNewsFavoriteAlreadyExists($newsPublishedId, $userPrimeId);
                    if ($hasFav) {
                        $newsFavoriteId = $news->getNewsFavoriteIdFromNewsPublishedIdAndUserPrimeId($newsPublishedId, $userPrimeId);
                        $isDeleted = $news->getIsDeletedFromNewsFavoriteId($newsFavoriteId);
                        if ($isDeleted > 0) {
                            $hasFav = 0;
                        } else {
                            $hasFav = 1;
                        }
                    } else {
                        $hasFav = 0;
                    }

                    if ($news->checkIfPrimeUserExistsInNewsPrimeViewers($newsPublishedId, $userId, $userPrimeId)) {
                        $hasViewed = 1;
                    } else {
                        $hasViewed = 0;
                    }

                    $canReview = 0;
                    if($isCreator > 0){
                        $canReview = 0;
                        $studentIsOnline = 1;
                        $studentUserPrimeId = $userPrimeId;
                    }else{
                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                        $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                        switch($userAccountType){
                            case "student":{
                                if($div->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId)){
                                    if($div->checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId,$studentId)){
                                        $canReview = 1;
                                    }else{
                                        $canReview = 0;
                                    }
                                }else{
                                    $canReview = 0;
                                }
                            }break;

                            case "guardian":{
                                $canReview = 0;
                            }break;

                            case "teacher":{
                                if($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0){
                                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                                    $teacherSchoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                                    if($schoolDivId == $teacherSchoolDivId){
                                        $canReview = 1;
                                    }else{
                                        $canReview = 0;
                                    }
                                }else{
                                    $canReview = 0;
                                }
                            }break;
                        }
                    }
                } else {
                    $studentUserPrimeId = 0;
                    $studentIsOnline = 0;
                    $canReview = 0;
                    $isCreator = 0;
                    $hasCommented = 0;
                    $isMute = 0;
                    $hasFav = 0;
                    $hasLiked = $news->hasUserIdAlreadyLikedNewsArticle($newsPublishedId, $userId, $isPrime);
                    if ($hasLiked) {
                        $hasLiked = 1;
                    } else {
                        $hasLiked = 0;
                    }

                    if ($news->checkIfUserExistsInNewsViewers($newsPublishedId, $userId)) {
                        $hasViewed = 1;
                    } else {
                        $hasViewed = 0;
                    }
                }

                array_push($responseListOfSchoolNewsArticles, array(
                    '1' => $newsPublishedId, // news_published_id
                    '2' => $isCreator, // is_creator
                    '3' => $hasLiked, // has_liked
                    '4' => $hasViewed, // has_viewed
                    '5' => $hasCommented, // has_commented
                    '6' => $isMute, // is_mute
                    '7' => $hasFav, // has_fav
                    '8' => $articleHeadline, // news_article_headline
                    '9' => $articleHeadlineImageLink, // news_article_headline_image_link
                    '10' => $room, // news_comment_room
                    '11' => $studentName, // news_student_name
                    '12' => $studentUserSubAccountType, // news_student_user_sub_account_type
                    '13' => $studentHasImage, // news_student_has_image
                    '14' => $studentImageLink, // news_student_image_link
                    '15' => $studentAbb, // news_student_abb
                    '16' => $schoolName, // news_school_name
                    '17' => $className, // news_class_name
                    '18' => $divName, // news_division_name
                    '19' => $likeCount, // news_like_count
                    '20' => $commentCount, // news_comment_count
                    '21' => $datePublishedTag, // news_date_published

                    'a' => $isPublished,
                    'b' => $isReviewed,
                    'c' => $isSubmitted,
                    'd' => $headerType,

                    'e' => $newsId,
                    'f' => $studentIsOnline,
                    'g' => $studentId,
                    'h' => $studentUserPrimeId,
                    'i' => $canReview,
                    'j' => $reviewText,
                    'k' => strtotime($datePublished)
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDistanceBetweenPointsNew($latitude1, $longitude1, $latitude2, $longitude2, $unit = 'km')
    {
        /// currently not used
        $theta = $longitude1 - $longitude2;
        $distance = (sin(deg2rad($latitude1)) * sin(deg2rad($latitude2))) +
            (cos(deg2rad($latitude1)) * cos(deg2rad($latitude2)) * cos(deg2rad($theta)));
        $distance = acos($distance);
        $distance = rad2deg($distance);
        $distance = $distance * 60 * 1.1515;

        switch ($unit) {
            case 'mi':
                break;
            case 'km' :
                $distance = $distance * 1.609344;
        }
        return (round($distance, 2));
    }

    public function listOfCampusBuzzNewsArticles($userLat, $userLong, $isPrime, $userId,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $school = new school();
        $news = new news();
        $general = new general();

        $schoolIsPrime = 1;
        $isDeleted = 0;
        $queryListOfSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted AND is_prime = $schoolIsPrime
            ORDER BY distance asc
            LIMIT 0 , 50;";

        $resultListOfSchools = mysqli_query($this->con, $queryListOfSchools);

        $responseListOfCampusBuzz = array();

        while ($row = mysqli_fetch_array($resultListOfSchools)) {
            $guestSchoolId = $row['guest_school_id'];
            $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
            $temp = $news->getListOfSchoolNewsArticles($schoolId,$isPrime,$userId,
                $userPrimeId,$userAccountId,$userSubAccountType);
            if (isset($temp)) {
                if($temp === array()){
                    /*Do nothing*/
                }else{
                    if(isset($responseListOfCampusBuzz)){
                        if ($responseListOfCampusBuzz === array()) {
                            $responseListOfCampusBuzz = $temp;
                        }else{
                            $responseListOfCampusBuzz = array_merge_recursive($responseListOfCampusBuzz,$temp);
                        }
                    }else{
                        $responseListOfCampusBuzz = $temp;
                    }
                }

            }
        }

        $responseListOfCampusBuzz = $general->valSortDes($responseListOfCampusBuzz,'k');

        if (isset($responseListOfCampusBuzz)) {
            return $responseListOfCampusBuzz;
        } else {
            return false;
        }
    }

    public function listOfStudentDeletedNewsArticles($userAccountId)
    {
        try {
            $isDeleted = 1;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $queryListOfSchoolNewsArticles = "select * from news where is_deleted = $isDeleted and student_id = $userAccountId order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {

                $newsPublishedId = $this->getNewsPublishedIdFromNewsId($row['news_id']);
                $likeCount = $this->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $this->getCommentCountFromNewsId($newsPublishedId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($row['student_id']);
                $studentName = $student->getStudentFullNameFromStudentId($row['student_id']);
                $studentHasImage = $student->getStudentHasImageFromStudentId($row['student_id']);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($row['student_id']);
                $studentAbb = $student->getStudentAbbFromStudentId($row['student_id']);
                $className = $class->getClassNameFromSchoolClassId($row['school_class_id']);
                $divName = $div->getDivisionNameFromSchoolDivisionId($row['school_div_id']);
                $schoolName = $school->getPrimeSchoolTitle($row['school_id']);

                array_push($responseListOfSchoolNewsArticles, array(
                    'news_id' => $row['news_id'],
                    'news_published_id' => $newsPublishedId,
                    'news_article_headline' => $row['article_headline'],
                    'news_article_headline_image_link' => $row['article_headline_image_link'],
                    'news_comment_room' => $row['room'],
                    'news_student_name' => $studentName,
                    'news_student_user_sub_account_type' => $studentUserSubAccountType,
                    'news_student_has_image' => $studentHasImage,
                    'news_student_image_link' => $studentImageLink,
                    'news_student_abb' => $studentAbb,
                    'news_school_name' => $schoolName,
                    'news_class_name' => $className,
                    'news_division_name' => $divName,
                    'news_like_count' => $likeCount,
                    'news_comment_count' => $commentCount,
                    'news_has_para_1' => $row['has_para_1'],
                    'news_has_para_2' => $row['has_para_2'],
                    'news_has_para_3' => $row['has_para_3'],
                    'news_has_para_4' => $row['has_para_4'],
                    'news_has_para_5' => $row['has_para_5'],
                    'news_article_para_1' => $row['article_para_1'],
                    'news_article_para_2' => $row['article_para_2'],
                    'news_article_para_3' => $row['article_para_3'],
                    'news_article_para_4' => $row['article_para_4'],
                    'news_article_para_5' => $row['article_para_5'],
                    'news_has_para_1_image' => $row['has_para_1_image'],
                    'news_has_para_2_image' => $row['has_para_2_image'],
                    'news_has_para_3_image' => $row['has_para_3_image'],
                    'news_has_para_4_image' => $row['has_para_4_image'],
                    'news_has_para_5_image' => $row['has_para_5_image'],
                    'news_para_1_image_link' => $row['para_1_image'],
                    'news_para_2_image_link' => $row['para_2_image'],
                    'news_para_3_image_link' => $row['para_3_image'],
                    'news_para_4_image_link' => $row['para_4_image'],
                    'news_para_5_image_link' => $row['para_5_image'],
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                $json = array('list_of_news_articles' => $responseListOfSchoolNewsArticles);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllDeletedNewsArticles()
    {
        try {
            $isDeleted = 1;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $queryListOfSchoolNewsArticles = "select * from news where is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {

                $newsPublishedId = $this->getNewsPublishedIdFromNewsId($row['news_id']);
                $likeCount = $this->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $this->getCommentCountFromNewsId($newsPublishedId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($row['student_id']);
                $studentName = $student->getStudentFullNameFromStudentId($row['student_id']);
                $studentHasImage = $student->getStudentHasImageFromStudentId($row['student_id']);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($row['student_id']);
                $studentAbb = $student->getStudentAbbFromStudentId($row['student_id']);
                $className = $class->getClassNameFromSchoolClassId($row['school_class_id']);
                $divName = $div->getDivisionNameFromSchoolDivisionId($row['school_div_id']);
                $schoolName = $school->getPrimeSchoolTitle($row['school_id']);

                array_push($responseListOfSchoolNewsArticles, array(
                    'news_id' => $row['news_id'],
                    'news_published_id' => $newsPublishedId,
                    'news_article_headline' => $row['article_headline'],
                    'news_article_headline_image_link' => $row['article_headline_image_link'],
                    'news_comment_room' => $row['room'],
                    'news_student_name' => $studentName,
                    'news_student_user_sub_account_type' => $studentUserSubAccountType,
                    'news_student_has_image' => $studentHasImage,
                    'news_student_image_link' => $studentImageLink,
                    'news_student_abb' => $studentAbb,
                    'news_school_name' => $schoolName,
                    'news_class_name' => $className,
                    'news_division_name' => $divName,
                    'news_like_count' => $likeCount,
                    'news_comment_count' => $commentCount,
                    'news_has_para_1' => $row['has_para_1'],
                    'news_has_para_2' => $row['has_para_2'],
                    'news_has_para_3' => $row['has_para_3'],
                    'news_has_para_4' => $row['has_para_4'],
                    'news_has_para_5' => $row['has_para_5'],
                    'news_article_para_1' => $row['article_para_1'],
                    'news_article_para_2' => $row['article_para_2'],
                    'news_article_para_3' => $row['article_para_3'],
                    'news_article_para_4' => $row['article_para_4'],
                    'news_article_para_5' => $row['article_para_5'],
                    'news_has_para_1_image' => $row['has_para_1_image'],
                    'news_has_para_2_image' => $row['has_para_2_image'],
                    'news_has_para_3_image' => $row['has_para_3_image'],
                    'news_has_para_4_image' => $row['has_para_4_image'],
                    'news_has_para_5_image' => $row['has_para_5_image'],
                    'news_para_1_image_link' => $row['para_1_image'],
                    'news_para_2_image_link' => $row['para_2_image'],
                    'news_para_3_image_link' => $row['para_3_image'],
                    'news_para_4_image_link' => $row['para_4_image'],
                    'news_para_5_image_link' => $row['para_5_image'],
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                $json = array('list_of_news_articles' => $responseListOfSchoolNewsArticles);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolDeletedNewsArticles($type)
    {
        try {
            $isDeleted = 1;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $queryListOfSchoolNewsArticles = "select * from news where is_deleted = $isDeleted and school_id = $type order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {

                $newsPublishedId = $this->getNewsPublishedIdFromNewsId($row['news_id']);
                $likeCount = $this->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $this->getCommentCountFromNewsId($newsPublishedId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($row['student_id']);
                $studentName = $student->getStudentFullNameFromStudentId($row['student_id']);
                $studentHasImage = $student->getStudentHasImageFromStudentId($row['student_id']);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($row['student_id']);
                $studentAbb = $student->getStudentAbbFromStudentId($row['student_id']);
                $className = $class->getClassNameFromSchoolClassId($row['school_class_id']);
                $divName = $div->getDivisionNameFromSchoolDivisionId($row['school_div_id']);
                $schoolName = $school->getPrimeSchoolTitle($row['school_id']);

                array_push($responseListOfSchoolNewsArticles, array(
                    'news_id' => $row['news_id'],
                    'news_published_id' => $newsPublishedId,
                    'news_article_headline' => $row['article_headline'],
                    'news_article_headline_image_link' => $row['article_headline_image_link'],
                    'news_comment_room' => $row['room'],
                    'news_student_name' => $studentName,
                    'news_student_user_sub_account_type' => $studentUserSubAccountType,
                    'news_student_has_image' => $studentHasImage,
                    'news_student_image_link' => $studentImageLink,
                    'news_student_abb' => $studentAbb,
                    'news_school_name' => $schoolName,
                    'news_class_name' => $className,
                    'news_division_name' => $divName,
                    'news_like_count' => $likeCount,
                    'news_comment_count' => $commentCount,
                    'news_has_para_1' => $row['has_para_1'],
                    'news_has_para_2' => $row['has_para_2'],
                    'news_has_para_3' => $row['has_para_3'],
                    'news_has_para_4' => $row['has_para_4'],
                    'news_has_para_5' => $row['has_para_5'],
                    'news_article_para_1' => $row['article_para_1'],
                    'news_article_para_2' => $row['article_para_2'],
                    'news_article_para_3' => $row['article_para_3'],
                    'news_article_para_4' => $row['article_para_4'],
                    'news_article_para_5' => $row['article_para_5'],
                    'news_has_para_1_image' => $row['has_para_1_image'],
                    'news_has_para_2_image' => $row['has_para_2_image'],
                    'news_has_para_3_image' => $row['has_para_3_image'],
                    'news_has_para_4_image' => $row['has_para_4_image'],
                    'news_has_para_5_image' => $row['has_para_5_image'],
                    'news_para_1_image_link' => $row['para_1_image'],
                    'news_para_2_image_link' => $row['para_2_image'],
                    'news_para_3_image_link' => $row['para_3_image'],
                    'news_para_4_image_link' => $row['para_4_image'],
                    'news_para_5_image_link' => $row['para_5_image'],
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                $json = array('list_of_news_articles' => $responseListOfSchoolNewsArticles);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentNewsArticles($isCreator, $schoolId, $studentId, $userId, $userPrimeId,
                                              $userAccountId, $userSubAccountType, $type)
    {
        try {
            /*
             * headerType = 0 = Published
             * headerType = 1 = Reviewed
             * headerType = 2 = Submitted
             * headerType = 3 = Draft
             * */

            $isDeleted = 0;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $user = new user();
            $news = new news();
            $classTeacher = new classTeacher();

            $responseListOfSchoolNewsArticles = array();

            if (strcasecmp($type, 'student') == 0) {
                $isPublished = 1;
                $queryListOfSchoolNewsArticles = "select news_id, article_headline, article_headline_image_link, room,
                date_modified, school_class_id, school_div_id,is_published, is_submitted, is_reviewed, review_message 
                from news where is_deleted = $isDeleted and student_id = $userAccountId and is_published = $isPublished
                order by date_modified desc;";
            }else{
                $queryListOfSchoolNewsArticles = "select news_id, article_headline, article_headline_image_link, room,
                date_modified, school_class_id, school_div_id,is_published, is_submitted, is_reviewed, review_message 
                from news where is_deleted = $isDeleted and student_id = $userAccountId order by date_modified desc;";
            }

            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                $newsId = $row['news_id'];
                $articleHeadline = $row['article_headline'];
                $articleHeadlineImageLink = $row['article_headline_image_link'];
                $room = $row['room'];
                $dateModified = $row['date_modified'];
                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];

                $isPublished = $row['is_published'];
                $isSubmitted = $row['is_submitted'];
                $isReviewed = $row['is_reviewed'];

                $reviewText = $row['review_message'];

                if ($isPublished > 0) {
                    $headerType = 0;
                } elseif ($isReviewed > 0) {
                    $headerType = 1;
                } else if ($isSubmitted > 0) {
                    $headerType = 2;
                } else {
                    $headerType = 3;
                }

                if($isPublished > 0){
                    $newsPublishedId = $news->getNewsPublishedIdFromNewsId($newsId);
                    $likeCount = $news->getLikeCountFromNewsId($newsPublishedId);
                    $commentCount = $news->getCommentCountFromNewsId($newsPublishedId);
                    $hasLiked = $news->hasUserPrimeIdAlreadyLikedNewsArticle($newsPublishedId, $userPrimeId);
                    $hasCommented = $news->checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $hasFav = $news->checkNewsFavoriteAlreadyExists($newsPublishedId, $userPrimeId);
                    $canReview = 0;
                    if ($news->checkIfPrimeUserExistsInNewsPrimeViewers($newsPublishedId, $userId, $userPrimeId)) {
                        $hasViewed = 1;
                    } else {
                        $hasViewed = 0;
                    }
                }else{
                    $newsPublishedId = 0;
                    $likeCount = 0;
                    $commentCount = 0;
                    $hasLiked = 0;
                    $hasCommented = 0;
                    $hasFav = 0;
                    $hasViewed = 0;
                    $canReview = 0;
                    if($isCreator > 0){
                        $canReview = 0;
                    }else{
                        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                        switch($userAccountType){
                            case "student":{
                                if($div->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId)){
                                    if($div->checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId,$studentId)){
                                        $canReview = 1;
                                    }else{
                                        $canReview = 0;
                                    }
                                }else{
                                    $canReview = 0;
                                }
                            }break;

                            case "guardian":{
                                $canReview = 0;
                            }break;

                            case "teacher":{
                                if($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0){
                                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                                    $teacherSchoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                                    if($schoolDivId == $teacherSchoolDivId){
                                        $canReview = 1;
                                    }else{
                                        $canReview = 0;
                                    }
                                }else{
                                    $canReview = 0;
                                }
                            }break;
                        }
                    }
                }

                $dateModified = getTimeAgo($dateModified);

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                $studentName = $student->getStudentFullNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                } else {
                    $studentImageLink = "";
                }

                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $divName = $div->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                if ($hasLiked) {
                    $hasLiked = 1;
                } else {
                    $hasLiked = 0;
                }

                if ($hasCommented) {
                    $hasCommented = 1;
                    $newsCommentUserId = $news->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isMute = $news->getIsMuteFromNewsCommentUserId($newsCommentUserId);
                } else {
                    $hasCommented = 0;
                    $isMute = 0;
                }

                if ($hasFav) {
                    $newsFavoriteId = $news->getNewsFavoriteIdFromNewsPublishedIdAndUserPrimeId($newsPublishedId, $userPrimeId);
                    $isDeleted = $news->getIsDeletedFromNewsFavoriteId($newsFavoriteId);
                    if ($isDeleted > 0) {
                        $hasFav = 0;
                    } else {
                        $hasFav = 1;
                    }
                } else {
                    $hasFav = 0;
                }

                array_push($responseListOfSchoolNewsArticles, array(
                    '1' => $newsPublishedId, // news_published_id
                    '2' => $isCreator, // is_creator
                    '3' => $hasLiked, // has_liked
                    '4' => $hasViewed, // has_viewed
                    '5' => $hasCommented, // has_commented
                    '6' => $isMute, // is_mute
                    '7' => $hasFav, // has_fav
                    '8' => $articleHeadline, // news_article_headline
                    '9' => $articleHeadlineImageLink, // news_article_headline_image_link
                    '10' => $room, // news_comment_room
                    '11' => $studentName, // news_student_name
                    '12' => $studentUserSubAccountType, // news_student_user_sub_account_type
                    '13' => $studentHasImage, // news_student_has_image
                    '14' => $studentImageLink, // news_student_image_link
                    '15' => $studentAbb, // news_student_abb
                    '16' => $schoolName, // news_school_name
                    '17' => $className, // news_class_name
                    '18' => $divName, // news_division_name
                    '19' => $likeCount, // news_like_count
                    '20' => $commentCount, // news_comment_count
                    '21' => $dateModified, // news_date_published

                    'a' => $isPublished,
                    'b' => $isReviewed,
                    'c' => $isSubmitted,
                    'd' => $headerType,

                    'e' => $newsId,
                    'f' => $studentIsOnline,
                    'g' => $studentId,
                    'h' => $studentUserPrimeId,
                    'i' => $canReview,
                    'j' => $reviewText
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFavNewsArticles($userPrimeId,$userAccountId,
                                          $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $user = new user();
            $news = new news();
            $classTeacher = new classTeacher();

            $isPublished = 1;
            $isReviewed = 0;
            $isSubmitted = 0;
            $headerType = 0;
            $reviewText = 0;
            
            
            $queryListOfFavNewsArticles = "select news_published_id from news_favorites where is_deleted = $isDeleted 
            and user_prime_id = $userPrimeId order by date_modified desc;";
            $resultListOfFavNewsArticles = mysqli_query($this->con, $queryListOfFavNewsArticles);
            $responseListOfFavNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfFavNewsArticles)) {
                $newsPublishedId = $row['news_published_id'];
                $newsId = $news->getNewsIdFromNewsPublishedId($newsPublishedId);
                $likeCount = $news->getLikeCountFromNewsId($newsPublishedId);
                $commentCount = $news->getCommentCountFromNewsId($newsPublishedId);
                $studentId = $news->getStudentIdFromNewsId($newsId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentName = $student->getStudentFullNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $schoolClassId = $news->getSchoolClassIdFromNewsId($newsId);
                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivId = $news->getSchoolDivisionIdFromNewsId($newsId);
                $divName = $div->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolId = $news->getSchoolIdFromNewsId($newsId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $articleHeadline = $news->getArticleHeadlineFromNewsId($newsId);
                $articleHeadlineImageLink = $news->getArticleHeadlineImageLinkFromNewsId($newsId);
                $room = $news->getRoomFromNewsId($newsId);
                $dateModified = $news->getDateModifiedFromNewsId($newsId);
                $dateModified = getTimeAgo($dateModified);
                $hasFav = 1;
                $hasViewed = 1;
                $hasCommented = $news->checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                if ($hasCommented) {
                    $hasCommented = 1;
                    $newsCommentUserId = $news->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isMute = $news->getIsMuteFromNewsCommentUserId($newsCommentUserId);
                }else{
                    $hasCommented = 0;
                    $isMute = 0;
                }

                $isCreator = $news->isNewsCreator($newsPublishedId, $userAccountId, $userSubAccountType);
                $hasLiked = $news->hasUserPrimeIdAlreadyLikedNewsArticle($newsPublishedId, $userPrimeId);
                if ($hasLiked) {
                    $hasLiked = 1;
                } else {
                    $hasLiked = 0;
                }

                $canReview = 0;
                if($isCreator > 0){
                    $canReview = 0;
                    $studentIsOnline = 1;
                    $studentUserPrimeId = $userPrimeId;
                }else{
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                    $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    switch($userAccountType){
                        case "student":{
                            if($div->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId)){
                                if($div->checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId,$studentId)){
                                    $canReview = 1;
                                }else{
                                    $canReview = 0;
                                }
                            }else{
                                $canReview = 0;
                            }
                        }break;

                        case "guardian":{
                            $canReview = 0;
                        }break;

                        case "teacher":{
                            if($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0){
                                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                                $teacherSchoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                                if($schoolDivId == $teacherSchoolDivId){
                                    $canReview = 1;
                                }else{
                                    $canReview = 0;
                                }
                            }else{
                                $canReview = 0;
                            }
                        }break;
                    }
                }

                array_push($responseListOfFavNewsArticles, array(
                    '1' => $newsPublishedId, // news_published_id
                    '2' => $isCreator, // is_creator
                    '3' => $hasLiked, // has_liked
                    '4' => $hasViewed, // has_viewed
                    '5' => $hasCommented, // has_commented
                    '6' => $isMute, // is_mute
                    '7' => $hasFav, // has_fav
                    '8' => $articleHeadline, // news_article_headline
                    '9' => $articleHeadlineImageLink, // news_article_headline_image_link
                    '10' => $room, // news_comment_room
                    '11' => $studentName, // news_student_name
                    '12' => $studentUserSubAccountType, // news_student_user_sub_account_type
                    '13' => $studentHasImage, // news_student_has_image
                    '14' => $studentImageLink, // news_student_image_link
                    '15' => $studentAbb, // news_student_abb
                    '16' => $schoolName, // news_school_name
                    '17' => $className, // news_class_name
                    '18' => $divName, // news_division_name
                    '19' => $likeCount, // news_like_count
                    '20' => $commentCount, // news_comment_count
                    '21' => $dateModified, // news_date_published

                    'a' => $isPublished,
                    'b' => $isReviewed,
                    'c' => $isSubmitted,
                    'd' => $headerType,

                    'e' => $newsId,
                    'f' => $studentIsOnline,
                    'g' => $studentId,
                    'h' => $studentUserPrimeId,
                    'i' => $canReview,
                    'j' => $reviewText
                ));
            }

            if (isset($responseListOfFavNewsArticles)) {
                return $responseListOfFavNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolDivIdFromNewsAuthorisesClassTeachersTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM news_authorisers_class_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function getSchoolDivIdFromNewsAuthorisesStudentsStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM news_authorisers_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function listOfStudentReviewNewsArticles($schoolId,$userAccountId,
                                                    $userSubAccountType,$reviewerSchoolDivId)
    {
        try {
            $isDeleted = 0;
            $isPublished = 0;
            $isSubmitted = 1;
            $isReviewed = 0;
            $canReview = 0;
            $reviewText = "";
            $headerType = 2;
            $newsPublishedId = 0;
            $hasViewed = 0;
            $hasCommented = 0;
            $isMute = 0;
            $hasFav = 0;
            $hasLiked = 0;
            $room = "";
            $likeCount = 0;
            $commentCount = 0;

            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $news = new news();
            $user = new user();

            $responseListOfSchoolNewsArticles = array();

            $queryListOfSchoolNewsArticles = "select news_id, article_headline, article_headline_image_link,
            date_modified, student_id, school_class_id from news where is_deleted = $isDeleted 
            and school_div_id = $reviewerSchoolDivId and is_published = $isPublished
            and is_reviewed = $isReviewed and is_submitted = $isSubmitted order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                $newsId = $row['news_id'];
                $articleHeadline = $row['article_headline'];
                $articleHeadlineImageLink = $row['article_headline_image_link'];
                $dateModified = $row['date_modified'];
                $studentId = $row['student_id'];
                $schoolClassId = $row['school_class_id'];

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentName = $student->getStudentFullNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $divName = $div->getDivisionNameFromSchoolDivisionId($reviewerSchoolDivId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);

                $isCreator = $news->isNewsCreator($newsPublishedId, $userAccountId, $userSubAccountType);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                if($isCreator > 0){
                    /*Do nothing*/
                }else{
                    array_push($responseListOfSchoolNewsArticles, array(
                        '1' => $newsPublishedId, // news_published_id
                        '2' => $isCreator, // is_creator
                        '3' => $hasLiked, // has_liked
                        '4' => $hasViewed, // has_viewed
                        '5' => $hasCommented, // has_commented
                        '6' => $isMute, // is_mute
                        '7' => $hasFav, // has_fav
                        '8' => $articleHeadline, // news_article_headline
                        '9' => $articleHeadlineImageLink, // news_article_headline_image_link
                        '10' => $room, // news_comment_room
                        '11' => $studentName, // news_student_name
                        '12' => $studentUserSubAccountType, // news_student_user_sub_account_type
                        '13' => $studentHasImage, // news_student_has_image
                        '14' => $studentImageLink, // news_student_image_link
                        '15' => $studentAbb, // news_student_abb
                        '16' => $schoolName, // news_school_name
                        '17' => $className, // news_class_name
                        '18' => $divName, // news_division_name
                        '19' => $likeCount, // news_like_count
                        '20' => $commentCount, // news_comment_count
                        '21' => $dateModified, // news_date_published

                        'a' => $isPublished,
                        'b' => $isReviewed,
                        'c' => $isSubmitted,
                        'd' => $headerType,

                        'e' => $newsId,
                        'f' => $studentIsOnline,
                        'g' => $studentId,
                        'h' => $studentUserPrimeId,
                        'i' => $canReview,
                        'j' => $reviewText
                    ));
                }
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherReviewNewsArticles($schoolId,$reviewerSchoolDivId)
    {
        try {
            $isDeleted = 0;
            $isPublished = 0;
            $isSubmitted = 1;
            $isReviewed = 0;
            $canReview = 1;
            $reviewText = "";
            $headerType = 2;
            $newsPublishedId = 0;
            $hasViewed = 0;
            $hasCommented = 0;
            $isMute = 0;
            $hasFav = 0;
            $hasLiked = 0;
            $room = "";
            $likeCount = 0;
            $commentCount = 0;

            $student = new student();
            $class = new classes();
            $div = new division();
            $school = new school();
            $user = new user();

            $responseListOfSchoolNewsArticles = array();

            $queryListOfSchoolNewsArticles = "select news_id, article_headline, article_headline_image_link,
            date_modified, student_id, school_class_id from news where is_deleted = $isDeleted 
            and school_div_id = $reviewerSchoolDivId and is_published = $isPublished
            and is_reviewed = $isReviewed and is_submitted = $isSubmitted order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                $newsId = $row['news_id'];
                $articleHeadline = $row['article_headline'];
                $articleHeadlineImageLink = $row['article_headline_image_link'];
                $dateModified = $row['date_modified'];
                $studentId = $row['student_id'];
                $schoolClassId = $row['school_class_id'];

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentName = $student->getStudentFullNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $divName = $div->getDivisionNameFromSchoolDivisionId($reviewerSchoolDivId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);

                $isCreator = 0;
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                $dateModified = getTimeAgo($dateModified);

                array_push($responseListOfSchoolNewsArticles, array(
                    '1' => $newsPublishedId, // news_published_id
                    '2' => $isCreator, // is_creator
                    '3' => $hasLiked, // has_liked
                    '4' => $hasViewed, // has_viewed
                    '5' => $hasCommented, // has_commented
                    '6' => $isMute, // is_mute
                    '7' => $hasFav, // has_fav
                    '8' => $articleHeadline, // news_article_headline
                    '9' => $articleHeadlineImageLink, // news_article_headline_image_link
                    '10' => $room, // news_comment_room
                    '11' => $studentName, // news_student_name
                    '12' => $studentUserSubAccountType, // news_student_user_sub_account_type
                    '13' => $studentHasImage, // news_student_has_image
                    '14' => $studentImageLink, // news_student_image_link
                    '15' => $studentAbb, // news_student_abb
                    '16' => $schoolName, // news_school_name
                    '17' => $className, // news_class_name
                    '18' => $divName, // news_division_name
                    '19' => $likeCount, // news_like_count
                    '20' => $commentCount, // news_comment_count
                    '21' => $dateModified, // news_date_published

                    'a' => $isPublished,
                    'b' => $isReviewed,
                    'c' => $isSubmitted,
                    'd' => $headerType,

                    'e' => $newsId,
                    'f' => $studentIsOnline,
                    'g' => $studentId,
                    'h' => $studentUserPrimeId,
                    'i' => $canReview,
                    'j' => $reviewText
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function isStudentNewsAuthoriser($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM news_authorisers_students WHERE student_id= ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function isTeacherNewsAuthoriser($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM news_authorisers_class_teachers WHERE teacher_id= ?;");
            $stmt->bind_param("i", $userAccountId);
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

    private function checkIfPrimeUserExistsInNewsPrimeViewers($newsPublishedId, $userId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_prime_viewer_id FROM news_prime_viewers WHERE news_published_id = ? 
            AND user_id = ? AND user_prime_id = ?;");
            $stmt->bind_param("iii", $newsPublishedId, $userId, $userPrimeId);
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

    private function checkIfUserExistsInNewsViewers($newsPublishedId, $userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_viewer_id FROM news_viewers WHERE news_published_id = ? 
            AND user_id = ?;");
            $stmt->bind_param("ii", $newsPublishedId, $userId);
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

    public function hasUserIdAlreadyLikedNewsArticle($newsPublishedId, $userId, $isPrime)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_like_id FROM news_likes WHERE news_published_id = ? AND user_id= ? AND is_prime = ?;");
            $stmt->bind_param("iii", $newsPublishedId, $userId, $isPrime);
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

    public function getNewsLikeIdFromUserIdAndIsPrime($newsPublishedId, $userId, $isPrime)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_like_id FROM news_likes WHERE news_published_id = ? AND user_id = ? AND is_prime = ?;");
            $stmt->bind_param("iii", $newsPublishedId, $userId, $isPrime);
            if ($stmt->execute()) {
                $stmt->bind_result($newsLikeId);
                $stmt->fetch();
                $stmt->close();
                return $newsLikeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function hasUserPrimeIdAlreadyLikedNewsArticle($newsPublishedId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_like_id FROM news_like_prime_users WHERE news_published_id = ? AND user_prime_id = ?;");
            $stmt->bind_param("ii", $newsPublishedId, $userPrimeId);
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

    public function getNewsLikeIdFromUserPrimeIdAndNewsPublishedId($newsPublishedId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_like_id FROM news_like_prime_users WHERE news_published_id = ? AND user_prime_id = ?;");
            $stmt->bind_param("ii", $newsPublishedId, $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsLikeId);
                $stmt->fetch();
                $stmt->close();
                return $newsLikeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromNewsLikeId($newsLikeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM news_likes WHERE news_like_id = ?;");
            $stmt->bind_param("i", $newsLikeId);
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

    public function setIsDeletedFromNewsLikeId($newsLikeId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_likes SET is_deleted = ?,date_modified = ? WHERE news_likes.news_like_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $newsLikeId);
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

    public function addLikeCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET like_count = (like_count + 1),date_modified = ? WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function removeLikeCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET like_count = (like_count - 1),date_modified = ? WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function addCommentCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET comment_count = (comment_count + 1),date_modified = ? WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function removeCommentCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET comment_count = (comment_count - 1),date_modified = ? WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function addFavCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET fav_count = (fav_count + 1),date_modified = ? 
            WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function removeFavCountToNewsArticle($newsPublishedId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_published SET fav_count = (fav_count - 1),date_modified = ? 
            WHERE news_published.news_published_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $newsPublishedId);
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

    public function hasViewedPrimeNews($newsPublishedId, $userId, $userPrimeId)
    {
        if ($this->checkIfPrimeUserExistsInNewsPrimeViewers($newsPublishedId, $userId, $userPrimeId)) {
            return true;
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO news_prime_viewers (news_published_id, user_id, user_prime_id) 
                VALUES (?,?,?);");
                $stmt->bind_param("iii", $newsPublishedId, $userId, $userPrimeId);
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
    }

    public function hasViewedNews($newsPublishedId, $userId)
    {
        if ($this->checkIfUserExistsInNewsViewers($newsPublishedId, $userId)) {
            return true;
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO news_viewers (news_published_id, user_id) 
                VALUES (?,?);");
                $stmt->bind_param("ii", $newsPublishedId, $userId);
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
    }

    public function likeNewsArticle($newsPublishedId, $userId)
    {
        // check if already liked
        $isPrime = 0;
        if ($this->hasUserIdAlreadyLikedNewsArticle($newsPublishedId, $userId, $isPrime)) {
            $newsLikeId = $this->getNewsLikeIdFromUserIdAndIsPrime($newsPublishedId, $userId, $isPrime);
            if ($this->getIsDeletedFromNewsLikeId($newsLikeId) > 0) {
                $isDeleted = 0;
                if ($this->setIsDeletedFromNewsLikeId($newsLikeId, $isDeleted)) {
                    $this->addLikeCountToNewsArticle($newsPublishedId);
                    return true;
                } else {
                    return false;
                }
            } else {
                $isDeleted = 1;
                if ($this->setIsDeletedFromNewsLikeId($newsLikeId, $isDeleted)) {
                    $this->removeLikeCountToNewsArticle($newsPublishedId);
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO news_likes (news_published_id, user_id, is_prime, is_deleted, date_created, date_modified) 
                VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isPrime = 0;
                $isDeleted = 0;
                $stmt->bind_param("iiiiss", $newsPublishedId, $userId, $isPrime, $isDeleted, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->addLikeCountToNewsArticle($newsPublishedId);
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

    public function likePrimeNewsArticle($newsPublishedId, $userId, $userPrimeId)
    {
        if ($this->hasUserPrimeIdAlreadyLikedNewsArticle($newsPublishedId, $userPrimeId)) {
            $newsLikeId = $this->getNewsLikeIdFromUserPrimeIdAndNewsPublishedId($newsPublishedId, $userPrimeId);
            if ($this->getIsDeletedFromNewsLikeId($newsLikeId) > 0) {
                $isDeleted = 0;
                if ($this->setIsDeletedFromNewsLikeId($newsLikeId, $isDeleted)) {
                    $this->addLikeCountToNewsArticle($newsPublishedId);
                    return true;
                } else {
                    return false;
                }
            } else {
                $isDeleted = 1;
                if ($this->setIsDeletedFromNewsLikeId($newsLikeId, $isDeleted)) {
                    $this->removeLikeCountToNewsArticle($newsPublishedId);
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO news_likes (news_published_id, user_id, is_prime, is_deleted, date_created, date_modified) 
                VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isPrime = 0;
                $isDeleted = 0;
                $stmt->bind_param("iiiiss", $newsPublishedId, $userId, $isPrime, $isDeleted, $dateCreated, $dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $newsLikeId = mysqli_insert_id($this->con);
                    $stmt->close();
                    $stmt = $this->con->prepare("INSERT INTO news_like_prime_users (news_like_id, news_published_id, user_prime_id, date_created) 
                    VALUES (?,?,?,?);");
                    $stmt->bind_param("iiis", $newsLikeId, $newsPublishedId, $userPrimeId, $dateCreated);
                    $stmt->execute();
                    $stmt->close();
                    $this->addLikeCountToNewsArticle($newsPublishedId);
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

    public function listOfImagesNewsArticle($newsId)
    {
        try {
            $isDeleted = 0;
            $queryListOfSchoolNewsArticles = "select * from news_image_gallery where is_deleted = $isDeleted and news_id = $newsId order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                array_push($responseListOfSchoolNewsArticles, array(
                    'news_image_gallery_id' => $row['news_image_gallery_id'],
                    'news_image_title' => $row['image_title'],
                    'news_image_link' => $row['image_link'],
                    'news_can_edit' => 0,
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                return $responseListOfSchoolNewsArticles;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCanEditImagesNewsArticle($newsId)
    {
        try {
            $isDeleted = 0;
            $queryListOfSchoolNewsArticles = "select * from news_image_gallery where is_deleted = $isDeleted 
            and news_id = $newsId order by date_modified desc;";
            $resultListOfSchoolNewsArticles = mysqli_query($this->con, $queryListOfSchoolNewsArticles);
            $responseListOfSchoolNewsArticles = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNewsArticles)) {
                array_push($responseListOfSchoolNewsArticles, array(
                    'news_image_gallery_id' => $row['news_image_gallery_id'],
                    'news_image_title' => $row['image_title'],
                    'news_image_link' => $row['image_link'],
                    'news_can_edit' => 1,
                    'news_date_published' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolNewsArticles)) {
                $json = array('list_of_images_news_articles' => $responseListOfSchoolNewsArticles);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_comments_user_id FROM news_comments_users WHERE news_published_id = ? 
            AND user_account_id= ? AND user_prime_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $newsPublishedId, $userAccountId, $userPrimeId, $userSubAccountType);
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

    public function checkNewsFavoriteAlreadyExists($newsPublishedId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_favorite_id FROM news_favorites WHERE user_prime_id = ? AND news_published_id = ?;");
            $stmt->bind_param("ii", $userPrimeId, $newsPublishedId);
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

    public function getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_comments_user_id FROM news_comments_users WHERE news_published_id = ? 
            AND user_account_id= ? AND user_prime_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $newsPublishedId, $userAccountId, $userPrimeId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($newsCommentUserId);
                $stmt->fetch();
                $stmt->close();
                return $newsCommentUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO news_comments_users (news_published_id, user_account_id, is_mute, 
            user_prime_id, user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isMute = 0;

            $stmt->bind_param("iiiisss", $newsPublishedId, $userAccountId, $isMute, $userPrimeId,
                $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createNewsFavoriteId($newsPublishedId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO news_favorites (news_published_id,
            user_prime_id, is_deleted,date_created,date_modified) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiiss", $newsPublishedId, $userPrimeId,
                $isDeleted, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function muteCommentNewsArticle($isMute, $newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $newsCommentUserId = $this->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
            try {
                $stmt = $this->con->prepare("UPDATE news_comments_users SET is_mute = ?,date_modified = ? WHERE news_comments_users.news_comments_user_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $isMute, $dateModified, $newsCommentUserId);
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
            if ($this->createNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $newsCommentUserId = $this->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                try {
                    $stmt = $this->con->prepare("UPDATE news_comments_users SET is_mute = ?,date_modified = ?
                    WHERE news_comments_users.news_comments_user_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isMute, $dateModified, $newsCommentUserId);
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
    }

    public function favNewsArticle($newsPublishedId, $userPrimeId)
    {
        if ($this->checkNewsFavoriteAlreadyExists($newsPublishedId, $userPrimeId)) {
            $newsFavoriteId = $this->getNewsFavoriteIdFromNewsPublishedIdAndUserPrimeId($newsPublishedId, $userPrimeId);
            $isDeleted = $this->getIsDeletedFromNewsFavoriteId($newsFavoriteId);
            if ($isDeleted > 0) {
                $isDeleted = 0;
            } else {
                $isDeleted = 1;
            }

            if ($this->setIsDeletedFromNewsFavoriteId($isDeleted, $newsFavoriteId)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createNewsFavoriteId($newsPublishedId, $userPrimeId)) {
                return true;
            } else {
                return false;
            }
        }
    }

    public function isNewsCreator($newsPublishedId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (strcasecmp($userAccountType, 'student') == 0) {
            /// Create
            $newsId = $this->getNewsIdFromNewsPublishedId($newsPublishedId);
            try {
                $stmt = $this->con->prepare("SELECT news_id FROM news WHERE news_id = ? AND student_id= ?;");
                $stmt->bind_param("ii", $newsId, $userAccountId);
                if ($stmt->execute()) {
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        // user existed
                        $stmt->close();
                        return 1;
                    } else {
                        // user not existed
                        $stmt->close();
                        return 0;
                    }
                } else {
                    $stmt->close();
                    return 0;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return 0;
            }
        } else {
            return 0;
        }
    }

    public function chatMessageNewsArticle($schoolId, $newsPublishedId, $message, $messageType,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $isNewsCreator = $this->isNewsCreator($newsPublishedId, $userAccountId, $userSubAccountType);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);

        if ($this->checkNewsCommentUserAlreadyExists($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $newsCommentUserId = $this->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
            try {
                $stmt = $this->con->prepare("INSERT INTO news_comment_message (news_comments_user_id, is_news_creator, message, 
                message_type, date_created,date_modified) VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iissss", $newsCommentUserId, $isNewsCreator, $message, $messageType, $dateCreated, $dateCreated);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();
                    $this->addCommentCountToNewsArticle($newsPublishedId);
                    $this->iAmInThisNewsArticle($newsPublishedId, $userId);
                    $this->notifyNewsCommentUsersOfNewComment($schoolId, $messageType, $message, $newsPublishedId,
                        $newsCommentUserId, $userPrimeId, $userAccountId, $userSubAccountType);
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
            if ($this->createNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $newsCommentUserId = $this->getNewsCommentUserId($newsPublishedId, $userPrimeId, $userAccountId, $userSubAccountType);
                try {
                    $stmt = $this->con->prepare("INSERT INTO news_comment_message (news_comments_user_id, is_news_creator, message, 
                    message_type, date_created,date_modified) VALUES (?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $stmt->bind_param("iissss", $newsCommentUserId, $isNewsCreator, $message, $messageType, $dateCreated, $dateCreated);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();
                        $this->addCommentCountToNewsArticle($newsPublishedId);
                        $this->iAmInThisNewsArticle($newsPublishedId, $userId);
                        $this->notifyNewsCommentUsersOfNewComment($schoolId, $messageType, $message, $newsPublishedId,
                            $newsCommentUserId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function getNewsAuthoriserIdFromStudentIdAndSchoolDivId($userAccountId,$newsSchoolDivId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_students WHERE student_id = ? 
            AND is_deleted = ? AND school_div_id = ?;");
            $stmt->bind_param("iii", $userAccountId, $isDeleted, $newsSchoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsAuthoriserId);
                $stmt->fetch();
                $stmt->close();
                return $newsAuthoriserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNewsAuthoriserIdFromTeacherIdAndSchoolDivId($userAccountId,$newsSchoolDivId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_class_teachers WHERE teacher_id = ? 
            AND is_deleted = ? AND school_div_id = ?;");
            $stmt->bind_param("iii", $userAccountId, $isDeleted, $newsSchoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsAuthoriserId);
                $stmt->fetch();
                $stmt->close();
                return $newsAuthoriserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function reviewNewsArticleStudent($schoolId, $newsId, $reviewMessage, $isPublished,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $news = new news();
            $newsSchoolDivId = $news->getSchoolDivisionIdFromNewsId($newsId);
            if($news->checkIfStudentExistsNonDeletedInNewsAuthorisesStudents($userAccountId,$newsSchoolDivId)){
                $newsAuthoriserId = $news->getNewsAuthoriserIdFromStudentIdAndSchoolDivId($userAccountId,$newsSchoolDivId);
                $isReviewed = 1;
                $isSubmitted = 0;

                $stmt = $this->con->prepare("UPDATE news SET is_published = ?,is_reviewed = ?,review_message = ?,
                review_left_by_authoriser_id = ?,is_submitted = ?,date_modified = ? WHERE news.news_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiisi", $isPublished, $isReviewed, $reviewMessage, $newsAuthoriserId,
                    $isSubmitted, $dateModified, $newsId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();

                    $school = new school();
                    $student = new student();

                    $studentUserAccountId = $this->getStudentIdFromNewsId($newsId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentUserAccountId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentUserAccountId);

                    $newsHeadlineImageLink = $this->getArticleHeadlineImageLinkFromNewsId($newsId);
                    $newsHeadlineTitle = $this->getArticleHeadlineFromNewsId($newsId);

                    if ($isPublished > 0) {
                        $likeCount = 0;
                        $commentCount = 0;
                        $favCount = 0;

                        $schoolLat = $school->getPrimeSchoolLatFromSchoolId($schoolId);
                        $schoolLan = $school->getPrimeSchoolLanFromSchoolId($schoolId);
                        try {
                            $stmt = $this->con->prepare("INSERT INTO news_published (news_authoriser_id, news_id, like_count, 
                            comment_count, fav_count, news_lat, news_lan, date_created, date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $stmt->bind_param("iiiiiddss", $newsAuthoriserId, $newsId, $likeCount, $commentCount,
                                $favCount, $schoolLat, $schoolLan, $dateCreated, $dateCreated);
                            if ($stmt->execute()) {
                                $newsPublishedId = mysqli_insert_id($this->con);
                                $stmt->close();

                                $this->notifyDivisionMonitorHasPublishedStudentArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                    $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);

                                $this->createNewsCommentUserId($newsPublishedId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);

                                $this->removeNewsPagesFlags($newsId);
                                return true;
                            } else {
                                return false;
                            }
                        } catch (Exception $e) {
                            echo 'Caught exception: ', $e->getMessage(), "\n";
                            return false;
                        }

                    } else {
                        $this->notifyDivisionMonitorHasAskedStudentToReviseAndResubmitArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                            $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                            $reviewMessage, $userPrimeId,
                            $userAccountId, $userSubAccountType);
                        return true;
                    }
                } else {
                    $stmt->close();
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


    public function reviewNewsArticleTeacher($schoolId, $newsId, $reviewMessage, $isPublished,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $news = new news();
            $newsSchoolDivId = $news->getSchoolDivisionIdFromNewsId($newsId);
            if($news->checkIfTeacherExistsNonDeletedInNewsAuthorisesClassTeachers($userAccountId,$newsSchoolDivId)){
                $newsAuthoriserId = $news->getNewsAuthoriserIdFromTeacherIdAndSchoolDivId($userAccountId,$newsSchoolDivId);
                $isReviewed = 1;
                $isSubmitted = 0;

                $stmt = $this->con->prepare("UPDATE news SET is_published = ?,is_reviewed = ?,review_message = ?,
                review_left_by_authoriser_id = ?,is_submitted = ?,date_modified = ? 
                WHERE news.news_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiisi", $isPublished, $isReviewed, $reviewMessage,
                    $newsAuthoriserId, $isSubmitted, $dateModified, $newsId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();

                    $school = new school();
                    $student = new student();

                    $studentUserAccountId = $this->getStudentIdFromNewsId($newsId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentUserAccountId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentUserAccountId);

                    $newsHeadlineImageLink = $this->getArticleHeadlineImageLinkFromNewsId($newsId);
                    $newsHeadlineTitle = $this->getArticleHeadlineFromNewsId($newsId);

                    if ($isPublished > 0) {
                        $likeCount = 0;
                        $commentCount = 0;
                        $favCount = 0;

                        $schoolLat = $school->getPrimeSchoolLatFromSchoolId($schoolId);
                        $schoolLan = $school->getPrimeSchoolLanFromSchoolId($schoolId);

                        try {
                            $stmt = $this->con->prepare("INSERT INTO news_published (news_authoriser_id, news_id, like_count, 
                            comment_count, fav_count, news_lat, news_lan, date_created, date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $stmt->bind_param("iiiiiddss", $newsAuthoriserId, $newsId, $likeCount, $commentCount,
                                $favCount, $schoolLat, $schoolLan, $dateCreated, $dateCreated);
                            if ($stmt->execute()) {
                                $stmt->bind_result($result);
                                $stmt->fetch();
                                $stmt->close();

                                $this->notifyTeacherHasPublishedStudentArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                    $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        } catch (Exception $e) {
                            echo 'Caught exception: ', $e->getMessage(), "\n";
                            return false;
                        }

                    } else {
                        $this->notifyTeacherHasAskedStudentToReviseAndResubmitArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                            $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                            $reviewMessage, $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    }
                } else {
                    $stmt->close();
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

    public function deleteImageNewsArticle($newsImageGalleryId)
    {
        $isDeleted = 1;
        try {
            $stmt = $this->con->prepare("UPDATE news_image_gallery SET is_deleted = ?,date_modified = ? 
            WHERE news_image_gallery.news_image_gallery_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $newsImageGalleryId);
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

    public function addImageNewsArticle($newsId, $imageTitle, $imageLink)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO news_image_gallery (news_id, image_title, 
                        image_link,is_deleted, date_created, date_modified) VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("ississ", $newsId, $imageTitle, $imageLink, $isDeleted, $dateCreated, $dateCreated);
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

    public function iAmInThisNewsArticle($newsPublishedId, $userId)
    {
        $user = new user();

        $userOnline = true;
        $activityTag = "news_comments_activity";
        $activitySubTag = "news_published_id_" . $newsPublishedId;
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }


    private function notifyDivisionMonitorsOfNewNewsArticle($schoolId, $schoolTitle, $articleHeadline, $articleHeadlineImageLink,
                                                            $userPrimeId, $userAccountId, $userSubAccountType,
                                                            $studentId, $studentUserPrimeId, $studentUserSubAccountType)
    {
        $users = new user();
        $typeId = "news_article_for_review";

        $newsCreatorUserName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsCreatorUserHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsCreatorUserImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);

        $userIsPrime = 1;

        $notificationHasImage = 1;
        $notificationImageLink = $articleHeadlineImageLink;

        if ($newsCreatorUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsCreatorUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $articleHeadline . " - News article needs to be reviewed !";
        $contentText = $newsCreatorUserName . " has submitted a news article for review.";

        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentId, $studentUserSubAccountType);
    }

    private function notifyClassTeacherOfNewNewsArticle($schoolId, $schoolTitle, $articleHeadline, $articleHeadlineImageLink,
                                                        $userPrimeId, $userAccountId, $userSubAccountType,
                                                        $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        $users = new user();
        $typeId = "news_article_for_review";

        $newsCreatorUserName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsCreatorUserHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsCreatorUserImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $studentUserId = $users->getUserIdFromPrimeId($teacherUserPrimeId);

        $userIsPrime = 1;

        $notificationHasImage = 1;
        $notificationImageLink = $articleHeadlineImageLink;

        if ($newsCreatorUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsCreatorUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $articleHeadline . " - News article needs to be reviewed !";
        $contentText = $newsCreatorUserName . " has submitted a news article for review.";

        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }


    private function notifyDivisionMonitorHasAskedStudentToReviseAndResubmitArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                                                                    $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                                                                                    $reviewMessage, $userPrimeId,
                                                                                    $userAccountId, $userSubAccountType)
    {
        $users = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $typeId = "news_article_needs_revision";

        $newsReviewerUserName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);

        $userIsPrime = 1;

        $notificationHasImage = 1;
        $notificationImageLink = $newsHeadlineImageLink;

        if ($newsReviewerUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsReviewerUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $newsHeadlineTitle . " - News article needs revision !";
        $contentText = "Division monitor - " . $newsReviewerUserName . " has asked you to review and resubmit your news article. Review comments - " . $reviewMessage;

        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);
    }

    private function notifyTeacherHasAskedStudentToReviseAndResubmitArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                                                            $studentUserSubAccountType, $newsHeadlineTitle,
                                                                            $newsHeadlineImageLink, $reviewMessage,
                                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $users = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $typeId = "news_article_needs_revision";

        $newsReviewerUserName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);

        $userIsPrime = 1;

        $notificationHasImage = 1;
        $notificationImageLink = $newsHeadlineImageLink;

        if ($newsReviewerUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsReviewerUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $newsHeadlineTitle . " - News article needs revision !";
        $contentText = "Class teacher - " . $newsReviewerUserName . " has asked you to review and resubmit your news article. Review comments - " . $reviewMessage;

        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);
    }

    private function notifyNewsCommentUsersOfNewComment($schoolId, $messageType, $message, $newsPublishedId,
                                                        $newsCommentUserId, $userPrimeId, $userAccountId,
                                                        $userSubAccountType)
    {
        $users = new user();
        $school = new school();

        if (strcasecmp($messageType, 'image') == 0) {
            $notificationHasImage = 1;
            $notificationImageLink = $message;
        } else {
            $notificationHasImage = 0;
            $notificationImageLink = "";
        }

        $newsId = $this->getNewsIdFromNewsPublishedId($newsPublishedId);
        $newsHeadlineTitle = $this->getArticleHeadlineFromNewsId($newsId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $typeId = "new_comment_on_news_article";
        $activitySubTag = "news_published_id_" . $newsPublishedId;

        $newsReviewerUserName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        if ($newsReviewerUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsReviewerUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $newsHeadlineTitle . " - New comment on news article";
        $lastMessage = $users->getLastMessage($message, $messageType);
        $contentText = $newsReviewerUserName . " - " . $lastMessage;

        $isMute = 0;
        $queryListOfNewsCommentUsers = "select news_comments_user_id, user_prime_id, user_account_id, user_sub_account_type 
        from news_comments_users where is_mute = $isMute and news_published_id = $newsPublishedId;";
        $resultListOfNewsCommentUsers = mysqli_query($this->con, $queryListOfNewsCommentUsers);
        while ($row = mysqli_fetch_array($resultListOfNewsCommentUsers)) {
            $currentNewsCommentUserId = $row['news_comments_user_id'];
            if ($currentNewsCommentUserId == $newsCommentUserId) {
                /*Do nothing*/
            } else {
                $newsCommentUserPrimeId = $row['user_prime_id'];
                $newsCommentUserAccountId = $row['user_account_id'];
                $newsCommentUserSubAccountType = $row['user_sub_account_type'];
                $newsCommentUserUserId = $users->getUserIdFromPrimeId($newsCommentUserPrimeId);
                $currentUserActivitySubTag = $users->getActivitySubTagFromUserId($newsCommentUserUserId);
                $userIsPrime = 1;

                if ($users->isUserOnline($newsCommentUserUserId)) {
                    if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                        /*Do nothing*/
                    } else {
                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $newsCommentUserUserId, $userIsPrime,
                            $newsCommentUserPrimeId, $newsCommentUserAccountId, $newsCommentUserSubAccountType);
                    }
                } else {
                    $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $newsCommentUserUserId, $userIsPrime,
                        $newsCommentUserPrimeId, $newsCommentUserAccountId, $newsCommentUserSubAccountType);
                }
            }
        }
    }

    private function notifyDivisionMonitorHasPublishedStudentArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                                                     $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                                                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $newsReviewerUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newsReviewerUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $publishingStudentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);

        $notificationHasImage = 1;
        $notificationImageLink = $newsHeadlineImageLink;

        if ($newsReviewerUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $newsReviewerUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $newsHeadlineTitle . " - New news article !";
        $contentText = $publishingStudentUserName . " has published a new news article.";

        $contentTitleTypeA = $newsHeadlineTitle . " - Your news article has been published !";
        $contentTextTypeA = "Division monitor " . $newsReviewerUserName . " has approved your article. Your article has been published in the school news feed.";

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

            if ($userAccountId == $studentUserAccountId) {
                $typeId = "your_news_article_published";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $typeId = "new_news_article";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
        }

        /*Guardians*/
        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolGuardians = "select prime_id, guardian_id, student_id, user_sub_account_type from prime_guardians 
        where is_deleted = $isDeleted and school_id = $schoolId and guardian_app_activate = $appActivated;";
        $resultListOfSchoolGuardians = mysqli_query($this->con, $queryListOfSchoolGuardians);
        while ($row = mysqli_fetch_array($resultListOfSchoolGuardians)) {
            $userPrimeId = $row['prime_id'];
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userIsPrime = 1;
            $userAccountId = $row['guardian_id'];
            $studentId = $row['student_id'];
            $userSubAccountType = $row['user_sub_account_type'];

            if ($studentId == $studentUserAccountId) {
                $typeId = "your_child_news_article_published";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $typeId = "new_news_article";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }
    }

    private function notifyTeacherHasPublishedStudentArticle($schoolId, $studentUserPrimeId, $studentUserAccountId,
                                                             $studentUserSubAccountType, $newsHeadlineTitle, $newsHeadlineImageLink,
                                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $newsReviewerUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);
        $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);

        $publishingStudentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType);

        $notificationHasImage = 1;
        $notificationImageLink = $newsHeadlineImageLink;

        if ($studentUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $studentUserImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $newsHeadlineTitle . " - New news article !";
        $contentText = $publishingStudentUserName . " has published a new news article.";

        $contentTitleTypeA = $newsHeadlineTitle . " - Your news article has been published !";
        $contentTextTypeA = "Class teacher " . $newsReviewerUserName . " has approved your article. Your article has been published in the school news feed.";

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

            if ($userAccountId == $studentUserAccountId) {
                $typeId = "your_news_article_published";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $typeId = "new_news_article";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
        }

        /*Guardians*/
        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolGuardians = "select prime_id, guardian_id, student_id, user_sub_account_type from prime_guardians 
        where is_deleted = $isDeleted and school_id = $schoolId and guardian_app_activate = $appActivated;";
        $resultListOfSchoolGuardians = mysqli_query($this->con, $queryListOfSchoolGuardians);
        while ($row = mysqli_fetch_array($resultListOfSchoolGuardians)) {
            $userPrimeId = $row['prime_id'];
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userIsPrime = 1;
            $userAccountId = $row['guardian_id'];
            $studentId = $row['student_id'];
            $userSubAccountType = $row['user_sub_account_type'];

            if ($studentId == $studentUserAccountId) {
                $typeId = "your_child_news_article_published";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $typeId = "new_news_article";
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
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

            $typeId = "new_news_article";
            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $userId, $userIsPrime,
                $userPrimeId, $userAccountId, $userSubAccountType);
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
            $largeIconAbb = "Ne";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "news";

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
            $largeIconAbb = "Ne";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $groupTag = "news";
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

    public function createNewsPage($newsId, $hasText, $text, $hasImage, $imageLink)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO news_pages (news_id, has_text, text,
            has_image,image_link,is_deleted,date_created,date_modified,is_flagged,flagged_reason)
             VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isFlagged = 0;
            $flaggedReason = "";

            $stmt->bind_param("iisisissis", $newsId, $hasText, $text, $hasImage, $imageLink,
                $isDeleted, $dateCreated, $dateCreated, $isFlagged, $flaggedReason);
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

    public function updateNewsPage($newsPageId, $hasText, $text, $hasImage, $imageLink, $isDeleted)
    {
        $news = new news();
        $newsId = $news->getNewsIdFromNewsPageId($newsPageId);

        if ($news->getIsSubmittedFromNewsId($newsId) > 0) {
            return false;
        } else if ($news->getIsPublishedFromNewsId($newsId) > 0) {
            return false;
        } else if ($news->getIsDeletedFromNewsId($newsId) > 0) {
            return false;
        } else {
            try {
                $stmt = $this->con->prepare("UPDATE news_pages SET has_text = ?, text = ?, has_image = ?,
            image_link = ?, is_deleted = ?,date_modified = ? WHERE news_pages.news_page_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isisisi", $hasText, $text, $hasImage, $imageLink, $isDeleted,
                    $dateModified, $newsPageId);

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
    }

    public function listOfNewsPages($isDeleted, $newsId, $userAccountId,$userSubAccountType)
    {
        try {
            $user = new user();
            $news = new news();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $canReviewNews = 0;

            switch($userAccountType){
                case "student":{
                    $newsSchoolDivId = $news->getSchoolDivisionIdFromNewsId($newsId);
                    if($news->checkIfStudentExistsNonDeletedInNewsAuthorisesStudents($userAccountId,$newsSchoolDivId)){
                        $canReviewNews = 1;
                    }else{
                        $canReviewNews = 0;
                    }
                }break;

                case "teacher":{
                    $newsSchoolDivId = $news->getSchoolDivisionIdFromNewsId($newsId);
                    if($news->checkIfTeacherExistsNonDeletedInNewsAuthorisesClassTeachers($userAccountId,$newsSchoolDivId)){
                        $canReviewNews = 1;
                    }else{
                        $canReviewNews = 0;
                    }
                }break;
            }

            $queryListOfNewsPages = "SELECT news_page_id, has_image, image_link,
            has_text, text, is_deleted, is_flagged, 
            flagged_reason FROM news_pages where news_id = $newsId and is_deleted = $isDeleted;";
            $responseListOfNewsPages = array();
            $news = new news();
            $isSubmitted = $news->getIsSubmittedFromNewsId($newsId);
            $isPublished = $news->getIsPublishedFromNewsId($newsId);

            $resultListOfNewsPages = mysqli_query($this->con, $queryListOfNewsPages);
            while ($row = mysqli_fetch_array($resultListOfNewsPages)) {
                $newsPageId = $row['news_page_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $hasText = $row['has_text'];
                $text = $row['text'];
                $isDeleted = $row['is_deleted'];

                $isFlagged = $row['is_flagged'];
                $isFlaggedReason = $row['flagged_reason'];

                array_push($responseListOfNewsPages, array(
                    '1' => $newsPageId,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $hasText,
                    '5' => $text,
                    '6' => $isDeleted,
                    '7' => $isSubmitted,
                    '8' => $isPublished,
                    '9' => $isFlagged,
                    'a' => $isFlaggedReason,
                    'b' => $canReviewNews
                ));
            }

            if (isset($responseListOfNewsPages)) {
                return $responseListOfNewsPages;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function flagNewsPage($newsPageId, $flagText)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_pages SET flagged_reason = ?, is_flagged = ?,
            date_modified = ? WHERE news_pages.news_page_id = ?;");
            $dateModified = getServerTimeComplete();
            $isFlagged = 1;
            $stmt->bind_param("sisi", $flagText, $isFlagged,
                $dateModified, $newsPageId);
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

    private function removeNewsPagesFlags($newsId)
    {
        $queryListOfNewsPages = "SELECT news_page_id 
        FROM news_pages where news_id = $newsId and is_flagged = 1;";
        $news = new news();
        $isFlagged = 0;
        $resultListOfNewsPages = mysqli_query($this->con, $queryListOfNewsPages);
        while ($row = mysqli_fetch_array($resultListOfNewsPages)) {
            $newsPageId = $row['news_page_id'];
            $news->setIsFlaggedFromNewsPageId($isFlagged, $newsPageId);
        }
    }

    private function setIsFlaggedFromNewsPageId($isFlagged, $newsPageId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_pages SET is_flagged = ?, date_modified = ? 
            WHERE news_pages.news_page_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isFlagged, $dateModified, $newsPageId);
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

    public function getNumberOfArticlesPublishedTodayFromSchoolId($schoolId)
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
            $queryListOfNewsToday = "select news_id from news where school_id = $schoolId and 
            is_deleted = 0 and date_created >= '$todayDate' and date_created < '$tomorrowDate' and is_published = 1;";
            $resultListOfNewsToday = mysqli_query($this->con, $queryListOfNewsToday);
            while ($row = mysqli_fetch_array($resultListOfNewsToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfArticlesPublishedAllTimeFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfNews = "select news_id from news where school_id = $schoolId and 
            is_deleted = 0 and is_published = 1;";
            $resultListOfNews = mysqli_query($this->con, $queryListOfNews);
            while ($row = mysqli_fetch_array($resultListOfNews)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfStudentCanReviewNewsFromSchoolDivId($schoolDivId, $userAccountId)
    {
        $division = new division();
        if($division->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId) > 0){
            if($division->checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId, $userAccountId)){
                return 1;
            }else{
                return 0;
            }
        }else{
            return 0;
        }
    }

    private function checkIfTeacherCanReviewNewsFromSchoolDivId($newsSchoolDivId, $userAccountId)
    {
        $classTeacher = new classTeacher();
        if($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0){
            if($classTeacher->schoolDivExitsInClassTeacher($newsSchoolDivId)){
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                $schoolDivClassTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($newsSchoolDivId);
                if($classTeacherId == $schoolDivClassTeacherId){
                    return 1;
                }else{
                    return 0;
                }
            }else{
                return 0;
            }
        }else{
            return 0;
        }
    }

    public function checkIfTeacherExistsInNewsAuthorisesClassTeachers($teacherId,$schoolDivId)
    {
        $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_class_teachers 
        WHERE school_div_id = ? AND teacher_id = ?;");
        $stmt->bind_param("ii", $schoolDivId, $teacherId);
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
    }

    public function checkIfTeacherExistsNonDeletedInNewsAuthorisesClassTeachers($teacherId,$schoolDivId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_class_teachers 
        WHERE school_div_id = ? AND teacher_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $schoolDivId, $teacherId, $isDeleted);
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
    }

    public function checkIfStudentExistsInNewsAuthorisesStudents($studentId,$schoolDivId)
    {
        $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_students 
        WHERE school_div_id = ? AND student_id = ?;");
        $stmt->bind_param("ii", $schoolDivId, $studentId);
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
    }

    public function checkIfStudentExistsNonDeletedInNewsAuthorisesStudents($studentId,$schoolDivId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT news_authoriser_id FROM news_authorisers_students 
        WHERE school_div_id = ? AND student_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $schoolDivId, $studentId, $isDeleted);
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
    }

    private function setIsDeletedFromNewsAuthoriserStudentId($isDeleted, $newsAuthorisesStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_authorisers_students SET is_deleted = ?, date_modified = ? 
            WHERE news_authorisers_students.news_authorisers_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $newsAuthorisesStudentId);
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

    private function setIsDeletedFromNewsAuthoriserClassTeacherId($isDeleted, $newsAuthorisesClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE news_authorisers_class_teachers SET is_deleted = ?, date_modified = ? 
            WHERE news_authorisers_class_teachers.news_authorisers_class_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $newsAuthorisesClassTeacherId);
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

    public function getIsDeletedFromNewsAuthoriserStudentId($newsAuthorisesStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM news_authorisers_students 
            WHERE news_authorisers_student_id = ?;");
            $stmt->bind_param("i", $newsAuthorisesStudentId);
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

    public function getIsDeletedFromNewsAuthoriserClassTeacherId($newsAuthorisesClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM news_authorisers_class_teachers 
            WHERE news_authorisers_class_teacher_id = ?;");
            $stmt->bind_param("i", $newsAuthorisesClassTeacherId);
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

    public function getNewsAuthoriserStudentIdFromStudentId($studentId,$schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_authorisers_student_id FROM news_authorisers_students 
            WHERE student_id = ? AND school_div_id = ?;");
            $stmt->bind_param("ii", $studentId,$schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsAuthorisesStudentId);
                $stmt->fetch();
                $stmt->close();
                return $newsAuthorisesStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNewsAuthoriserClassTeacherIdFromTeacherIdAndSchoolDivId($teacherId,$schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT news_authorisers_class_teacher_id FROM news_authorisers_class_teachers 
            WHERE teacher_id = ? AND school_div_id = ?;");
            $stmt->bind_param("ii", $teacherId,$schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($newsAuthorisesClassTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $newsAuthorisesClassTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeStudentNewsAuthoriser($studentId,$schoolDivId)
    {
        try {
            $news = new news();
            if($news->checkIfStudentExistsInNewsAuthorisesStudents($studentId,$schoolDivId)){
                $newsAuthorisesStudentId = $news->getNewsAuthoriserStudentIdFromStudentId($studentId,$schoolDivId);
                $isDeleted = $news->getIsDeletedFromNewsAuthoriserStudentId($newsAuthorisesStudentId);
                if($isDeleted > 0){
                    $isDeleted = 0;
                    if($news->setIsDeletedFromNewsAuthoriserStudentId($isDeleted,$newsAuthorisesStudentId)){
                        return true;
                    }else{
                        return false;
                    }
                }else{
                    return true;
                }
            }else{
                $stmt = $this->con->prepare("INSERT INTO news_authorisers (is_student, date_created)
                VALUES (?,?);");
                $dateCreated = getServerTimeComplete();
                $isStudent = 1;

                $stmt->bind_param("is", $isStudent, $dateCreated);
                if ($stmt->execute()) {
                    $newsAuthorisesId = mysqli_insert_id($this->con);
                    $stmt->close();

                    $isDeleted = 0;

                    $stmt = $this->con->prepare("INSERT INTO news_authorisers_students (student_id, school_div_id,
                    news_authoriser_id, is_deleted, date_created, date_modified) VALUES (?,?,?,?,?,?);");
                    $stmt->bind_param("iiiiss", $studentId,$schoolDivId,$newsAuthorisesId,
                        $isDeleted, $dateCreated, $dateCreated);
                    $stmt->execute();
                    $stmt->close();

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

    public function makeTeacherNewsAuthoriser($teacherId,$schoolDivId)
    {
        try {
            $news = new news();
            if($news->checkIfTeacherExistsInNewsAuthorisesClassTeachers($teacherId,$schoolDivId)){
                $newsAuthorisesClassTeacherId = $news->getNewsAuthoriserClassTeacherIdFromTeacherIdAndSchoolDivId($teacherId,$schoolDivId);
                $isDeleted = $news->getIsDeletedFromNewsAuthoriserClassTeacherId($newsAuthorisesClassTeacherId);
                if($isDeleted > 0){
                    $isDeleted = 0;
                    if($news->setIsDeletedFromNewsAuthoriserClassTeacherId($isDeleted,$newsAuthorisesClassTeacherId)){
                        return true;
                    }else{
                        return false;
                    }
                }else{
                    return true;
                }
            }else{
                $stmt = $this->con->prepare("INSERT INTO news_authorisers (is_student, date_created)
                VALUES (?,?);");
                $dateCreated = getServerTimeComplete();
                $isStudent = 0;

                $stmt->bind_param("is", $isStudent, $dateCreated);
                if ($stmt->execute()) {
                    $newsAuthorisesId = mysqli_insert_id($this->con);
                    $stmt->close();

                    $isDeleted = 0;

                    $stmt = $this->con->prepare("INSERT INTO news_authorisers_class_teachers (teacher_id, school_div_id,
                    news_authoriser_id, is_deleted, date_created, date_modified) VALUES (?,?,?,?,?,?);");
                    $stmt->bind_param("iiiiss", $teacherId, $schoolDivId, $newsAuthorisesId,
                        $isDeleted, $dateCreated, $dateCreated);
                    $stmt->execute();
                    $stmt->close();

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

    public function removeStudentAsNewsAuthoriser($studentId,$schoolDivId)
    {
        try {
            $news = new news();
            if($news->checkIfStudentExistsInNewsAuthorisesStudents($studentId,$schoolDivId)){
                $newsAuthorisesStudentId = $news->getNewsAuthoriserStudentIdFromStudentId($studentId,$schoolDivId);
                $isDeleted = $news->getIsDeletedFromNewsAuthoriserStudentId($newsAuthorisesStudentId);
                if($isDeleted == 0){
                    $isDeleted = 1;
                    if($news->setIsDeletedFromNewsAuthoriserStudentId($isDeleted,$newsAuthorisesStudentId)){
                        return true;
                    }else{
                        return false;
                    }
                }else{
                    return true;
                }
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeTeacherAsNewsAuthoriser($teacherId,$schoolDivId)
    {
        try {
            $news = new news();
            if($news->checkIfTeacherExistsInNewsAuthorisesClassTeachers($teacherId,$schoolDivId)){
                $newsAuthorisesClassTeacherId = $news->getNewsAuthoriserClassTeacherIdFromTeacherIdAndSchoolDivId($teacherId,$schoolDivId);
                $isDeleted = $news->getIsDeletedFromNewsAuthoriserClassTeacherId($newsAuthorisesClassTeacherId);
                if($isDeleted == 0){
                    $isDeleted = 1;
                    if($news->setIsDeletedFromNewsAuthoriserClassTeacherId($isDeleted,$newsAuthorisesClassTeacherId)){
                        return true;
                    }else{
                        return false;
                    }
                }else{
                    return true;
                }
            }else{
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeStudentAllNewsAuthoriser($studentId)
    {
        $queryListOfNewsAuthoriser = "SELECT news_authorisers_student_id FROM 
        news_authorisers_students where student_id = $studentId and is_deleted = 0;";
        $news = new news();
        $isDeleted = 1;
        $resultListOfNewsAuthoriser = mysqli_query($this->con, $queryListOfNewsAuthoriser);
        while ($row = mysqli_fetch_array($resultListOfNewsAuthoriser)) {
            $newsAuthorisesStudentId = $row['news_authorisers_student_id'];
            $news->setIsDeletedFromNewsAuthoriserStudentId($isDeleted,$newsAuthorisesStudentId);
        }
    }

    public function removeTeacherAllNewsAuthoriser($teacherId)
    {
        $queryListOfNewsAuthoriser = "SELECT news_authorisers_class_teacher_id FROM 
        news_authorisers_class_teachers where teacher_id = $teacherId and is_deleted = 0;";
        $news = new news();
        $isDeleted = 1;
        $resultListOfNewsAuthoriser = mysqli_query($this->con, $queryListOfNewsAuthoriser);
        while ($row = mysqli_fetch_array($resultListOfNewsAuthoriser)) {
            $newsAuthorisesClassTeacherId = $row['news_authorisers_class_teacher_id'];
            $news->setIsDeletedFromNewsAuthoriserClassTeacherId($isDeleted,$newsAuthorisesClassTeacherId);
        }
    }
}

