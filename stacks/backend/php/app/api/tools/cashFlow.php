<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class cashFlow
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createCashFlow($cashFlowMonthlyId, $isIncome,
                                   $title, $cashFlowType, $userPrimeId,
                                   $userAccountId, $userSubAccountType,
                                   $amount,$schoolId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO cash_flow (cash_flow_monthly_id, is_income, title, is_deleted, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,
            date_modified,type,amount,school_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iisiiissssdi", $cashFlowMonthlyId, $isIncome, $title, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $cashFlowType, $amount, $schoolId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createCashFlowSalary($cashFlowMonthlyId, $title, $userPrimeId,
                                         $userAccountId, $userSubAccountType, $salaryId,
                                         $amount)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO cash_flow (cash_flow_monthly_id, is_income, title, is_deleted, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,
            date_modified,type,amount) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isIncome = 0;
            $cashFlowType = "salary";

            $stmt->bind_param("iisiiissssd", $cashFlowMonthlyId, $isIncome, $title, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $cashFlowType, $amount);
            if ($stmt->execute()) {
                $cashFlowId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO cash_flow_salaries (cash_flow_id, salary_id) 
                VALUES (?,?);");
                $stmt->bind_param("ii", $cashFlowId, $salaryId);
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

    public function createCashFlowFee($cashFlowMonthlyId, $title, $userPrimeId,
                                      $userAccountId, $userSubAccountType, $feeStudentId,
                                      $amount)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO cash_flow (cash_flow_monthly_id, is_income, title, is_deleted, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,
            date_modified,type,amount) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isIncome = 1;
            $cashFlowType = "student_fee";

            $stmt->bind_param("iisiiissssd", $cashFlowMonthlyId, $isIncome, $title, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $cashFlowType, $amount);
            if ($stmt->execute()) {
                $cashFlowId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO cash_flow_fees (cash_flow_id, fee_student_id) 
                VALUES (?,?);");
                $stmt->bind_param("ii", $cashFlowId, $feeStudentId);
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

    public function updateCashFlow($cashFlowId, $isIncome, $title,
                                   $cashFlowType, $isDeleted, $userPrimeId, $userAccountId,
                                   $userSubAccountType, $total)
    {
        try {
            $stmt = $this->con->prepare("UPDATE cash_flow SET is_income = ?, title = ?, 
            type = ?, is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?, amount = ? WHERE cash_flow.cash_flow_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("issiiissdi", $isIncome, $title, $cashFlowType, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateModified, $total, $cashFlowId);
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

    public function deleteCashFlow($cashFlowId, $isDeleted, $userPrimeId, $userAccountId,
                                   $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE cash_flow SET is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE cash_flow.cash_flow_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iiissi", $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateModified, $cashFlowId);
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

    public function listOfMonthsOfSchoolCashFlow($schoolId)
    {
        try {
            $responseListOfMonthlyCashFlow = array();

            $queryListOfMonthlyCashFlow = "select for_the_month_of, cash_flow_monthly_id 
            from cash_flow_monthly where school_id = $schoolId order by for_the_month_of desc;";
            $resultListOfMonthlyCashFlow = mysqli_query($this->con, $queryListOfMonthlyCashFlow);
            while ($row = mysqli_fetch_array($resultListOfMonthlyCashFlow)) {
                $cashFlowMonthlyId = $row['cash_flow_monthly_id'];
                $forTheMonthOf = $row['for_the_month_of'];

                $forTheMonthOfAbb = new DateTime($forTheMonthOf);
                $forTheMonthOfAbb = $forTheMonthOfAbb->format('M');

                $forTheMonthOf = new DateTime($forTheMonthOf);
                $forTheMonthOf = $forTheMonthOf->format('F, Y');

                $earning = 0;
                $deductions = 0;

                $queryListOfCashFlow = "select is_income, amount 
                from cash_flow where cash_flow_monthly_id = $cashFlowMonthlyId and is_deleted = 0
                order by date_created desc;";
                $resultListOfCashFlow = mysqli_query($this->con, $queryListOfCashFlow);
                while ($row = mysqli_fetch_array($resultListOfCashFlow)) {
                    $isIncome = $row['is_income'];
                    $amount = $row['amount'];
                    if ($isIncome > 0) {
                        $earning = $earning + $amount;
                    } else {
                        $deductions = $deductions + $amount;
                    }
                }

                $responseListOfCashFlowEarningsHeaders = array();
                $responseListOfCashFlowDeductionsHeaders = array();

                $queryListOfCashFlowHeaders = "select distinct type from cash_flow 
                where cash_flow_monthly_id = $cashFlowMonthlyId and is_deleted = 0
                order by date_created desc;";
                $resultListOfCashFlowHeaders = mysqli_query($this->con, $queryListOfCashFlowHeaders);
                while ($row = mysqli_fetch_array($resultListOfCashFlowHeaders)) {
                    $type = $row['type'];

                    $totalCashFlow = 0;
                    $iterator = 0;
                    $queryListOfCashFlowHeadersData = "select amount 
                    from cash_flow where cash_flow_monthly_id = $cashFlowMonthlyId and is_deleted = 0
                    and type = '$type' and is_income = 1 order by date_created desc;";
                    $resultListOfCashFlowHeadersData = mysqli_query($this->con, $queryListOfCashFlowHeadersData);
                    while ($row = mysqli_fetch_array($resultListOfCashFlowHeadersData)) {
                        $amount = $row['amount'];
                        $totalCashFlow = $totalCashFlow + $amount;
                        $iterator++;
                    }

                    if($iterator > 0){
                        array_push($responseListOfCashFlowEarningsHeaders, array(
                            '1' => $type,
                            '2' => $totalCashFlow
                        ));
                    }


                    $totalCashFlow = 0;
                    $iterator = 0;
                    $queryListOfCashFlowHeadersData = "select amount 
                    from cash_flow where cash_flow_monthly_id = $cashFlowMonthlyId and is_deleted = 0
                    and type = '$type' and is_income = 0 order by date_created desc;";
                    $resultListOfCashFlowHeadersData = mysqli_query($this->con, $queryListOfCashFlowHeadersData);
                    while ($row = mysqli_fetch_array($resultListOfCashFlowHeadersData)) {
                        $amount = $row['amount'];
                        $totalCashFlow = $totalCashFlow + $amount;
                        $iterator++;
                    }

                    if($iterator > 0){
                        array_push($responseListOfCashFlowDeductionsHeaders, array(
                            '1' => $type,
                            '2' => $totalCashFlow
                        ));
                    }
                }

                array_push($responseListOfMonthlyCashFlow, array(
                    '1' => $cashFlowMonthlyId,
                    '2' => $forTheMonthOf,
                    '3' => $earning,
                    '4' => $deductions,
                    '5' => $forTheMonthOfAbb,
                    '6' => $responseListOfCashFlowEarningsHeaders,
                    '7' => $responseListOfCashFlowDeductionsHeaders
                ));
            }

            if (isset($responseListOfMonthlyCashFlow)) {
                return $responseListOfMonthlyCashFlow;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolCashFlowMonthly($cashFlowMonthlyId)
    {
        try {
            $user = new user();
            $isDeleted = 0;

            $responseListOfCashFlows = array();
            $queryListOfCashFlows = "select cash_flow_id, is_income, type, amount, title,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created
            from cash_flow where is_deleted = $isDeleted and cash_flow_monthly_id = $cashFlowMonthlyId 
            order by date_created desc;";
            $resultListOfCashFlows = mysqli_query($this->con, $queryListOfCashFlows);
            while ($row = mysqli_fetch_array($resultListOfCashFlows)) {
                $cashFlowId = $row['cash_flow_id'];
                $isIncome = $row['is_income'];
                $type = $row['type'];
                $amount = $row['amount'];
                $cashFlowTitle = $row['title'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);

                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                array_push($responseListOfCashFlows, array(
                    '1' => $cashFlowId,
                    '2' => $isIncome,
                    '3' => $type,
                    '4' => $amount,
                    '5' => $cashFlowTitle,
                    '6' => $createdByUserName,
                    '7' => $createdByUserHasImage,
                    '8' => $createdByUserImageLink,
                    '9' => $createdByUserAbb,
                    'a' => $createdByUserSubAccountType,
                    'b' => $dateCreated
                ));
            }

            if (isset($responseListOfCashFlows)) {
                return $responseListOfCashFlows;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function cashFlowManager()
    {
        /* Run on the First of every month*/
        try {
            $cashFlow = new cashFlow();
            $todayDate = getTodayDate();

            $firstDayOfMonthDate = new DateTime($todayDate);
            $firstDayOfMonthDate->modify('first day of this month');
            $firstDayOfMonthDate = $firstDayOfMonthDate->format("Y-m-d");

            $queryListOfClients = "SELECT school_id FROM subscription_clients WHERE is_active = 1 
            ORDER BY date_created DESC;";
            $resultListOfClients = mysqli_query($this->con, $queryListOfClients);
            while ($row = mysqli_fetch_array($resultListOfClients)) {
                $schoolId = $row['school_id'];
                if ($cashFlow->checkIfCashFlowMonthExistsForCurrentMonth($schoolId, $firstDayOfMonthDate)) {
                    /*Do nothing*/
                } else {
                    /*Create*/
                    $cashFlow->createCashFlowMonth($schoolId, $firstDayOfMonthDate);
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function checkIfCashFlowMonthExistsForCurrentMonth($schoolId, $firstDayOfMonthDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT cash_flow_monthly_id FROM cash_flow_monthly WHERE school_id = ? AND 
            for_the_month_of = ?;");
            $stmt->bind_param("is", $schoolId, $firstDayOfMonthDate);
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

    private function createCashFlowMonth($schoolId, $firstDayOfMonthDate)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO cash_flow_monthly (school_id, for_the_month_of) 
            VALUES (?,?);");
            $stmt->bind_param("is", $schoolId, $firstDayOfMonthDate);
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

    public function selectCashFlowMonth($schoolId)
    {
        try {
            $responseListOfCashFlowMonths = array();
            $queryListOfCashFlowMonths = "select for_the_month_of, cash_flow_monthly_id 
            from cash_flow_monthly where school_id = $schoolId order by for_the_month_of desc;";
            $resultListOfCashFlowMonths = mysqli_query($this->con, $queryListOfCashFlowMonths);
            while ($row = mysqli_fetch_array($resultListOfCashFlowMonths)) {
                $cashFlowMonthlyId = $row['cash_flow_monthly_id'];
                $forTheMonthOf = $row['for_the_month_of'];

                $forTheMonthOfAbb = new DateTime($forTheMonthOf);
                $forTheMonthOfAbb = $forTheMonthOfAbb->format('M');

                $forTheMonthOf = new DateTime($forTheMonthOf);
                $forTheMonthOf = $forTheMonthOf->format('F, Y');

                array_push($responseListOfCashFlowMonths, array(
                    '1' => $cashFlowMonthlyId,
                    '2' => $forTheMonthOf,
                    '3' => "",
                    '4' => 0,
                    '5' => "",
                    '6' => $forTheMonthOfAbb
                ));
            }

            if (isset($responseListOfCashFlowMonths)) {
                return $responseListOfCashFlowMonths;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCashFlowMonthlyIdFromSchoolIdAndFirstMonth($schoolId, $firstDayOfMonthDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT cash_flow_monthly_id FROM cash_flow_monthly 
            WHERE school_id = ? AND for_the_month_of = ?;");
            $stmt->bind_param("is", $schoolId, $firstDayOfMonthDate);
            if ($stmt->execute()) {
                $stmt->bind_result($cashMonthlyFlowId);
                $stmt->fetch();
                $stmt->close();
                return $cashMonthlyFlowId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCashFlowIdFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT cash_flow_id FROM cash_flow_salaries 
            WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($cashFlowId);
                $stmt->fetch();
                $stmt->close();
                return $cashFlowId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTitleFromCashFlowId($cashFlowId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM cash_flow 
            WHERE cash_flow_id = ?;");
            $stmt->bind_param("i", $cashFlowId);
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
}

