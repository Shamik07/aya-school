<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class task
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

        $this->pdo_con = $db->pdoConnect();
    }

    public function performOneMinuteTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "1minTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('exam.php');
                require_once('examCoach.php');
                require_once('attendance.php');
                require_once('notice.php');
                require_once('fee.php');

                $attendance = new attendance();
                $notice = new notice();
                $exam = new exam();
                $examCoach = new examCoach();
                $fee = new fee();

                $attendance->testEmployeeDailyAndHourlyAttendanceAreLive();
                $attendance->testStudentAttendance();

                $notice->notifyNotificationManager();

                $exam->examManager();
                $examCoach->notificationManagerExamCoach();

                $fee->feeManager();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function performTwoMinuteTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "2minTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('timetable.php');
                require_once('event.php');
                require_once('feedback.php');
                require_once('plan.php');
                require_once('assign.php');

                $timetable = new timetable();
                $event = new event();

                $feedback = new feedback();
                $plan = new plan();
                $assign = new assign();

                $timetable->notificationManagerTimetableDaily();
                $timetable->timetableDailyManager();
                $event->notificationManagerEvents();

                $feedback->checkFeedbackExpiry();
                $plan->planManager();
                $assign->assignManager();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function performFiveMinuteTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "5minTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('subscription.php');
                require_once('timetable.php');
                require_once('assignment.php');
                require_once('vacancy.php');
                require_once('session.php');

                $subscription = new subscription();
                $timetable = new timetable();
                $vacancy = new vacancy();
                $assignment = new assignment();
                $session = new session();

                $subscription->subscriptionClientRunningBillManager();
                $vacancy->manageVacancy();
                $timetable->notificationManagerTimetable();

                $assignment->assignmentManager();
                $session->popQuizManager();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function perform60MinuteTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "60minTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('holiday.php');

                $holiday = new holiday();

                $holiday->holidayNotificationsManager();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function perform12hourTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "12hourTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('subscription.php');

                $subscription = new subscription();
                $subscription->setResetCheckSubscriptionUserCounter();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function perform12hourTaskAlt()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "12hourTaskAlt";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('timetable.php');

                $timetable = new timetable();
                $timetable->generateTimetable();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function performDailyTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "dailyTask";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('attendance.php');
                require_once('exam.php');
                require_once('examCoach.php');
                require_once('school.php');

                $attendance = new attendance();
                $exam = new exam();
                $examCoach = new examCoach();
                $school = new school();

                $attendance->generateAttendanceDailyStudentList();
                $attendance->generateEmployeeDailyAttendanceList();
                $attendance->generateEmployeeHourlyAttendanceList();

                $exam->examDailyDaysLeft();
                $setDaysLeft = true;
                $examCoach->initializeStudentSubjectEvaluation($setDaysLeft);

                $school->checkForPotentialClients();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function performDailyTaskAlt()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "dailyTaskAlt";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('subscription.php');
                require_once('attendance.php');
                require_once('quiz.php');
                require_once('user.php');

                $subscription = new subscription();
                $attendance = new attendance();
                $quiz = new quiz();
                $user = new user();

                $subscription->subscriptionBillManager();
                $attendance->generateAttendancePeriodStudentList();
                $quiz->manageWeeklyRanking();
                $user->logDailyApiPerformance();
                $user->checkForClientNotesReminders();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function perform1stDayOfMonthTask()
    {
        $taskLogId = 0;
        try {
            $user = new user();
            $taskName = "1stDayOfMonth";
            $taskLogId = $user->createTaskEntryFromTaskName($taskName);
            if ($taskLogId > 0) {
                require_once('employees.php');
                require_once('salary.php');
                require_once('classes.php');
                require_once('cashFlow.php');
                require_once('school.php');

                $employees = new employees();
                $salary = new salary();
                $classes = new classes();
                $cashFlow = new cashFlow();
                $school = new school();

                $employees->monthlyEmployeePerformanceReviewCreationCheck();
                $salary->salaryManager();
                $classes->defaultersListCheck();
                $cashFlow->cashFlowManager();
                $school->resetNewGoogleSchools();

                return $taskLogId;
            } else {
                return $taskLogId;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return $taskLogId;
        }
    }

    public function removeFalseIsCompletedFromLog($taskName)
    {
        try {
            $user = new user();
            $queryListOfTasks = "select task_log_id from task_log where is_completed = 0 
            and task_name = '$taskName';";
            $resultListOfTasks = mysqli_query($this->con, $queryListOfTasks);
            while ($row = mysqli_fetch_array($resultListOfTasks)) {
                $taskLogId = $row['task_log_id'];
                $user->setIsCompletedWithErrorAndTaskProcessingTimeFromTaskLogId(1, 1.0, $taskLogId, $taskName);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeAllFalseIsCompletedFromLog()
    {
        try {
            $user = new user();
            $queryListOfTasks = "SELECT task_log_id, task_name FROM task_log WHERE is_completed = 0;";
            $resultListOfTasks = mysqli_query($this->con, $queryListOfTasks);
            while ($row = mysqli_fetch_array($resultListOfTasks)) {
                $taskLogId = $row['task_log_id'];
                $taskName =  $row['task_name'];
                $user->setIsCompletedWithErrorAndTaskProcessingTimeFromTaskLogId(1, 1.0, $taskLogId, $taskName);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function test($taskName)
    {
        try {
            $isCompleted = 0;

            // calling stored procedure command
            $sql = 'CALL CheckIfInCompletedTaskExistsInTaskLogFromTaskName(:taskName,:isCompleted)';

            // prepare for execution of the stored procedure
            $stmt = $this->pdo_con->prepare($sql);

            // pass value to the command
            $stmt->bindParam(':taskName', $taskName, PDO::PARAM_STR);
            $stmt->bindParam(':isCompleted', $isCompleted, PDO::PARAM_INT);

            // execute the stored procedure
            if ($stmt->execute()) {
                $result = (int) $stmt->fetchColumn();

                if ($result > 0) {
                    $stmt->closeCursor();
                    return true;
                } else {
                    $stmt->closeCursor();
                    return false;
                }
            } else {
                $stmt->closeCursor();
                return false;
            }
        } catch (PDOException $e) {
            die("Error occurred:" . $e->getMessage());
        }
    }

    public function checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)
    {
        try {
            $isCompleted = 0;

            // calling stored procedure command
            $sql = 'CALL CheckIfInCompletedTaskExistsInTaskLogFromTaskName(:taskName,:isCompleted)';

            // prepare for execution of the stored procedure
            $stmt = $this->pdo_con->prepare($sql);

            // pass value to the command
            $stmt->bindParam(':taskName', $taskName, PDO::PARAM_STR);
            $stmt->bindParam(':isCompleted', $isCompleted, PDO::PARAM_INT);

            // execute the stored procedure
            if ($stmt->execute()) {
                $result = (int) $stmt->fetchColumn();

                if ($result > 0) {
                    $stmt->closeCursor();
                    return true;
                } else {
                    $stmt->closeCursor();
                    return false;
                }
            } else {
                $stmt->closeCursor();
                return false;
            }
        } catch (PDOException $e) {
            die("Error occurred:" . $e->getMessage());
        }

       /*try {
           $isCompleted = 0;
           $stmt = $this->con->prepare("SELECT task_log_id FROM task_log WHERE task_name = ?
           AND is_completed = ?;");
           $stmt->bind_param("si", $taskName, $isCompleted);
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
       }*/
    }

    private function getLastPerformedInCompleteTaskLogIdFromTaskName($taskName)
    {
        try {
            $taskLogId = 0;
            $queryListOfLastNotification = "select task_log_id from task_log
                        where task_name = '$taskName' and is_completed = 0 
                        order by date_completed desc limit 1;";
            $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
            while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
                $taskLogId = $row['task_log_id'];
            }
            return $taskLogId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function curateAllTasks()
    {
        $user = new user();
        $task = new task();

        $timeRightNow = getServerTimeComplete();
        $timeRightNowStrtToTime = strtotime($timeRightNow);

        $taskName = "1minTask";
        $averageProcessingTime = 40;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $oneMinute = 60;
                    $oneMinute = $oneMinute - $averageProcessingTime;
                    if ($difference > $oneMinute) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "2minTask";
        $averageProcessingTime = 55;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $twoMinute = 60 * 2;
                    $twoMinute = $twoMinute - $averageProcessingTime;
                    if ($difference > $twoMinute) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "5minTask";
        $averageProcessingTime = 40;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $fiveMinute = 60 * 5;
                    $fiveMinute = $fiveMinute - $averageProcessingTime;
                    if ($difference > $fiveMinute) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "60minTask";
        $averageProcessingTime = 30;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $oneHour = 60 * 60;
                    $oneHour = $oneHour - $averageProcessingTime;
                    if ($difference > $oneHour) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "12hourTask";
        $averageProcessingTime = 330;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $halfDay = 60 * 60 * 12;
                    $halfDay = $halfDay - $averageProcessingTime;
                    if ($difference > $halfDay) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "12hourTaskAlt";
        $averageProcessingTime = 330;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $halfDay = 60 * 60 * 12;
                    $halfDay = $halfDay - $averageProcessingTime;
                    if ($difference > $halfDay) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "dailyTask";
        $averageProcessingTime = 60;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $oneDay = 60 * 60 * 24;
                    $oneDay = $oneDay - $averageProcessingTime;
                    if ($difference > $oneDay) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }

        $taskName = "dailyTaskAlt";
        $averageProcessingTime = 60;
        if ($task->checkIfInCompletedTaskExistsInTaskLogFromTaskName($taskName)) {
            $lastPerformedTaskLogId = $task->getLastPerformedInCompleteTaskLogIdFromTaskName($taskName);
            if ($lastPerformedTaskLogId > 0) {
                $dateCompleted = $user->getDateCompletedFromTaskLogId($lastPerformedTaskLogId);
                $dateCompletedStrtToTime = strtotime($dateCompleted);
                if ($timeRightNowStrtToTime > $dateCompletedStrtToTime) {
                    $difference = $timeRightNowStrtToTime - $dateCompletedStrtToTime;
                    $oneDay = 60 * 60 * 24;
                    $oneDay = $oneDay - $averageProcessingTime;
                    if ($difference > $oneDay) {
                        $task->removeFalseIsCompletedFromLog($taskName);
                    }
                }
            }
        }
    }
}

