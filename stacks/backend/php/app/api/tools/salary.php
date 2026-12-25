<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class salary
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'employees.php';
        require_once 'user.php';
        require_once 'subscription.php';
        require_once 'cashFlow.php';
        require_once 'school.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                                 $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                                 $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                                 $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                                 $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                                 $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                                 $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                                 $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                                 $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                                 $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                                 $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                                 $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                                 $isTemplate, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO salary (salary_month_id, is_template, employee_id, earnings, deductions, 
            school_id, salary_released, date_created, date_modified, number_of_earnings_components, number_of_deductions_components,
            is_deleted) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $salaryReleased = 0;

            if($isTemplate > 0){
                $salaryMonthId = null;
            }

            if (!$numberOfEarningsComponents > 0) {
                $earningsTitleOne = "";
                $earningsAmountOne = 0;
            }

            if (!$numberOfEarningsComponents > 1) {
                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;
            }

            if (!$numberOfEarningsComponents > 2) {
                $earningsTitleThree = "";
                $earningsAmountThree = 0;
            }

            if (!$numberOfEarningsComponents > 3) {
                $earningsTitleFour = "";
                $earningsAmountFour = 0;
            }

            if (!$numberOfEarningsComponents > 4) {
                $earningsTitleFive = "";
                $earningsAmountFive = 0;
            }

            if (!$numberOfEarningsComponents > 5) {
                $earningsTitleSix = "";
                $earningsAmountSix = 0;
            }

            if (!$numberOfEarningsComponents > 6) {
                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;
            }

            if (!$numberOfEarningsComponents > 7) {
                $earningsTitleEight = "";
                $earningsAmountEight = 0;
            }

            if (!$numberOfEarningsComponents > 8) {
                $earningsTitleNine = "";
                $earningsAmountNine = 0;
            }

            if (!$numberOfEarningsComponents > 9) {
                $earningsTitleTen = "";
                $earningsAmountTen = 0;
            }

            if (!$numberOfDeductionsComponents > 0) {
                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;
            }

            if (!$numberOfDeductionsComponents > 1) {
                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;
            }

            if (!$numberOfDeductionsComponents > 2) {
                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;
            }

            if (!$numberOfDeductionsComponents > 3) {
                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;
            }

            if (!$numberOfDeductionsComponents > 4) {
                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;
            }

            if (!$numberOfDeductionsComponents > 5) {
                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;
            }

            if (!$numberOfDeductionsComponents > 6) {
                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;
            }

            if (!$numberOfDeductionsComponents > 7) {
                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;
            }

            if (!$numberOfDeductionsComponents > 8) {
                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;
            }

            if (!$numberOfDeductionsComponents > 9) {
                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;
            }

            $isDeleted = 0;

            $earnings = $earningsAmountOne + $earningsAmountTwo + $earningsAmountThree + $earningsAmountFour + $earningsAmountFive +
                $earningsAmountSix + $earningsAmountSeven + $earningsAmountEight + $earningsAmountNine + $earningsAmountTen;

            $deductions = $deductionsAmountOne + $deductionsAmountTwo + $deductionsAmountThree + $deductionsAmountFour + $deductionsAmountFive +
                $deductionsAmountSix + $deductionsAmountSeven + $deductionsAmountEight + $deductionsAmountNine + $deductionsAmountTen;

            $stmt->bind_param("iiiiiiissiii", $salaryMonthId, $isTemplate, $employeeId, $earnings, $deductions, $schoolId,
                $salaryReleased, $dateCreated, $dateCreated, $numberOfEarningsComponents, $numberOfDeductionsComponents, $isDeleted);
            if ($stmt->execute()) {
                $salaryId = mysqli_insert_id($this->con);
                $stmt->close();

                $salary = new salary();

                if ($numberOfEarningsComponents > 0) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleOne,
                        $earningsAmountOne, 1);
                }

                if ($numberOfEarningsComponents > 1) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleTwo,
                        $earningsAmountTwo, 2);
                }

                if ($numberOfEarningsComponents > 2) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleThree,
                        $earningsAmountThree, 3);
                }

                if ($numberOfEarningsComponents > 3) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleFour,
                        $earningsAmountFour, 4);
                }

                if ($numberOfEarningsComponents > 4) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleFive,
                        $earningsAmountFive, 5);
                }

                if ($numberOfEarningsComponents > 5) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleSix,
                        $earningsAmountSix, 6);
                }

                if ($numberOfEarningsComponents > 6) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleSeven,
                        $earningsAmountSeven, 7);
                }

                if ($numberOfEarningsComponents > 7) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleEight,
                        $earningsAmountEight, 8);
                }

                if ($numberOfEarningsComponents > 8) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleNine,
                        $earningsAmountNine, 9);
                }

                if ($numberOfEarningsComponents > 9) {
                    $salary->createEarningsComponent($salaryId, $earningsTitleTen,
                        $earningsAmountTen, 10);
                }

                if ($numberOfDeductionsComponents > 0) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleOne,
                        $deductionsAmountOne, 1);
                }

                if ($numberOfDeductionsComponents > 1) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleTwo,
                        $deductionsAmountTwo, 2);
                }

                if ($numberOfDeductionsComponents > 2) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleThree,
                        $deductionsAmountThree, 3);
                }

                if ($numberOfDeductionsComponents > 3) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleFour,
                        $deductionsAmountFour, 4);
                }

                if ($numberOfDeductionsComponents > 4) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleFive,
                        $deductionsAmountFive, 5);
                }

                if ($numberOfDeductionsComponents > 5) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleSix,
                        $deductionsAmountSix, 6);
                }

                if ($numberOfDeductionsComponents > 6) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleSeven,
                        $deductionsAmountSeven, 7);
                }

                if ($numberOfDeductionsComponents > 7) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleEight,
                        $deductionsAmountEight, 8);
                }

                if ($numberOfDeductionsComponents > 8) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleNine,
                        $deductionsAmountNine, 9);
                }

                if ($numberOfDeductionsComponents > 9) {
                    $salary->createDeductionsComponent($salaryId, $deductionsTitleTen,
                        $deductionsAmountTen, 10);
                }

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

    public function updateSalary($salaryId, $numberOfEarningsComponents, $numberOfDeductionsComponents,
                                 $earningsTitleOne, $earningsAmountOne, $earningsTitleTwo, $earningsAmountTwo,
                                 $earningsTitleThree, $earningsAmountThree, $earningsTitleFour, $earningsAmountFour,
                                 $earningsTitleFive, $earningsAmountFive, $earningsTitleSix, $earningsAmountSix,
                                 $earningsTitleSeven, $earningsAmountSeven, $earningsTitleEight, $earningsAmountEight,
                                 $earningsTitleNine, $earningsAmountNine, $earningsTitleTen, $earningsAmountTen,
                                 $deductionsTitleOne, $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                                 $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                                 $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                                 $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                                 $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                                 $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary SET earnings = ?, deductions = ?, 
            number_of_earnings_components = ?, number_of_deductions_components = ?, date_modified = ? 
            WHERE salary.salary_id = ?;");

            $dateModified = getServerTimeComplete();

            if (!$numberOfEarningsComponents > 0) {
                $earningsTitleOne = "";
                $earningsAmountOne = 0;
            }

            if (!$numberOfEarningsComponents > 1) {
                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;
            }

            if (!$numberOfEarningsComponents > 2) {
                $earningsTitleThree = "";
                $earningsAmountThree = 0;
            }

            if (!$numberOfEarningsComponents > 3) {
                $earningsTitleFour = "";
                $earningsAmountFour = 0;
            }

            if (!$numberOfEarningsComponents > 4) {
                $earningsTitleFive = "";
                $earningsAmountFive = 0;
            }

            if (!$numberOfEarningsComponents > 5) {
                $earningsTitleSix = "";
                $earningsAmountSix = 0;
            }

            if (!$numberOfEarningsComponents > 6) {
                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;
            }

            if (!$numberOfEarningsComponents > 7) {
                $earningsTitleEight = "";
                $earningsAmountEight = 0;
            }

            if (!$numberOfEarningsComponents > 8) {
                $earningsTitleNine = "";
                $earningsAmountNine = 0;
            }

            if (!$numberOfEarningsComponents > 9) {
                $earningsTitleTen = "";
                $earningsAmountTen = 0;
            }

            if (!$numberOfDeductionsComponents > 0) {
                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;
            }

            if (!$numberOfDeductionsComponents > 1) {
                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;
            }

            if (!$numberOfDeductionsComponents > 2) {
                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;
            }

            if (!$numberOfDeductionsComponents > 3) {
                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;
            }

            if (!$numberOfDeductionsComponents > 4) {
                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;
            }

            if (!$numberOfDeductionsComponents > 5) {
                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;
            }

            if (!$numberOfDeductionsComponents > 6) {
                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;
            }

            if (!$numberOfDeductionsComponents > 7) {
                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;
            }

            if (!$numberOfDeductionsComponents > 8) {
                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;
            }

            if (!$numberOfDeductionsComponents > 9) {
                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;
            }

            $earnings = $earningsAmountOne + $earningsAmountTwo + $earningsAmountThree + $earningsAmountFour + $earningsAmountFive +
                $earningsAmountSix + $earningsAmountSeven + $earningsAmountEight + $earningsAmountNine + $earningsAmountTen;

            $deductions = $deductionsAmountOne + $deductionsAmountTwo + $deductionsAmountThree + $deductionsAmountFour + $deductionsAmountFive +
                $deductionsAmountSix + $deductionsAmountSeven + $deductionsAmountEight + $deductionsAmountNine + $deductionsAmountTen;

            $stmt->bind_param("ddiisi", $earnings, $deductions, $numberOfEarningsComponents,
                $numberOfDeductionsComponents, $dateModified, $salaryId);
            if ($stmt->execute()) {
                $stmt->close();

                $salary = new salary();

                $salaryReleased = $salary->getSalaryReleasedFromSalaryId($salaryId);
                $isTemplate = $salary->getIsTemplateFromSalaryId($salaryId);

                if ($isTemplate > 0) {
                    $salary->notifyEmployeeOfSalaryPackageChanges($salaryId, $schoolId, $earningsAmountOne,
                        $earningsAmountTwo, $earningsAmountThree, $earningsAmountFour,
                        $earningsAmountFive, $earningsAmountSix, $earningsAmountSeven,
                        $earningsAmountEight,$earningsAmountNine, $earningsAmountTen,
                        $deductionsAmountOne, $deductionsAmountTwo, $deductionsAmountThree,
                        $deductionsAmountFour,$deductionsAmountFive, $deductionsAmountSix,
                        $deductionsAmountSeven, $deductionsAmountEight,$deductionsAmountNine,
                        $deductionsAmountTen);
                } else if ($salaryReleased > 0) {
                    $cashFlow = new cashFlow();

                    $cashFlowId = $cashFlow->getCashFlowIdFromSalaryId($salaryId);
                    $title = $cashFlow->getTitleFromCashFlowId($cashFlowId);
                    $total = $earnings - $deductions;
                    $cashFlowType = "salary";
                    $cashFlow->updateCashFlow($cashFlowId, 0, $title,
                        $cashFlowType, 0, $userPrimeId, $userAccountId,
                        $userSubAccountType,$total);

                    $salary->notifyEmployeeOfSalaryChanges($salaryId, $schoolId, $earningsAmountOne,
                        $earningsAmountTwo, $earningsAmountThree, $earningsAmountFour,
                        $earningsAmountFive, $earningsAmountSix, $earningsAmountSeven,
                        $earningsAmountEight,$earningsAmountNine, $earningsAmountTen,
                        $deductionsAmountOne, $deductionsAmountTwo, $deductionsAmountThree,
                        $deductionsAmountFour,$deductionsAmountFive, $deductionsAmountSix,
                        $deductionsAmountSeven, $deductionsAmountEight,$deductionsAmountNine,
                        $deductionsAmountTen);
                }else{
                    $salaryMonthId = $salary->getSalaryMonthIdFromSalaryId($salaryId);
                    $isUploaded = $salary->getIsUploadedFromSalaryMonthId($salaryMonthId);

                    if($isUploaded > 0){
                        /*Do nothing*/
                    }else if($salary->checkIfAllSalariesOfMonthAreUploaded($salaryMonthId)){
                        $isUploaded = 1;
                        $salary->setIsUploadedFromSalaryMonthId($isUploaded,$salaryMonthId);
                    }
                }

                if ($numberOfEarningsComponents > 0) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 1)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 1);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleOne,
                            $earningsAmountOne, 1);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleOne,
                            $earningsAmountOne, 1);
                    }
                }

                if ($numberOfDeductionsComponents > 0) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 1)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 1);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleOne,
                            $deductionsAmountOne, 1);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleOne,
                            $deductionsAmountOne, 1);
                    }
                }

                if ($numberOfEarningsComponents > 1) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 2)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 2);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleTwo,
                            $earningsAmountTwo, 2);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleTwo,
                            $earningsAmountTwo, 2);
                    }
                }

                if ($numberOfDeductionsComponents > 1) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 2)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 2);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleTwo,
                            $deductionsAmountTwo, 2);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleTwo,
                            $deductionsAmountTwo, 2);
                    }
                }

                if ($numberOfEarningsComponents > 2) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 3)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 3);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleThree,
                            $earningsAmountThree, 3);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleThree,
                            $earningsAmountThree, 3);
                    }
                }

                if ($numberOfDeductionsComponents > 2) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 3)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 3);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleThree,
                            $deductionsAmountThree, 3);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleThree,
                            $deductionsAmountThree, 3);
                    }
                }

                if ($numberOfEarningsComponents > 3) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 4)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 4);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleFour,
                            $earningsAmountFour, 4);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleFour,
                            $earningsAmountFour, 4);
                    }
                }

                if ($numberOfDeductionsComponents > 3) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 4)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 4);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleFour,
                            $deductionsAmountFour, 4);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleFour,
                            $deductionsAmountFour, 4);
                    }
                }

                if ($numberOfEarningsComponents > 4) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 5)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 5);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleFive,
                            $earningsAmountFive, 5);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleFive,
                            $earningsAmountFive, 5);
                    }
                }

                if ($numberOfDeductionsComponents > 4) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 5)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 5);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleFive,
                            $deductionsAmountFive, 5);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleFive,
                            $deductionsAmountFive, 5);
                    }
                }

                if ($numberOfEarningsComponents > 5) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 6)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 6);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleSix,
                            $earningsAmountSix, 6);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleSix,
                            $earningsAmountSix, 6);
                    }
                }

                if ($numberOfDeductionsComponents > 5) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 6)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 6);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleSix,
                            $deductionsAmountSix, 6);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleSix,
                            $deductionsAmountSix, 6);
                    }
                }

                if ($numberOfEarningsComponents > 6) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 7)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 7);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleSeven,
                            $earningsAmountSeven, 7);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleSeven,
                            $earningsAmountSeven, 7);
                    }
                }

                if ($numberOfDeductionsComponents > 6) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 7)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 7);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleSeven,
                            $deductionsAmountSeven, 7);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleSeven,
                            $deductionsAmountSeven, 7);
                    }
                }

                if ($numberOfEarningsComponents > 7) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 8)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 8);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleEight,
                            $earningsAmountEight, 8);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleEight,
                            $earningsAmountEight, 8);
                    }
                }

                if ($numberOfDeductionsComponents > 7) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 8)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 8);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleEight,
                            $deductionsAmountEight, 8);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleEight,
                            $deductionsAmountEight, 8);
                    }
                }

                if ($numberOfEarningsComponents > 8) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 9)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 9);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleNine,
                            $earningsAmountNine, 9);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleNine,
                            $earningsAmountNine, 9);
                    }
                }

                if ($numberOfDeductionsComponents > 8) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 9)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 9);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleNine,
                            $deductionsAmountNine, 9);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleNine,
                            $deductionsAmountNine, 9);
                    }
                }

                if ($numberOfEarningsComponents > 9) {
                    if ($salary->checkIfEarningComponentExists($salaryId, 10)) {
                        $earningsComponentId = $salary->getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber(
                            $salaryId, 10);
                        $salary->updateEarningsComponent($earningsComponentId, $earningsTitleTen,
                            $earningsAmountTen, 10);
                    } else {
                        $salary->createEarningsComponent($salaryId, $earningsTitleTen,
                            $earningsAmountTen, 10);
                    }
                }

                if ($numberOfDeductionsComponents > 9) {
                    if ($salary->checkIfDeductionComponentExists($salaryId, 10)) {
                        $deductionsComponentId = $salary->getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber(
                            $salaryId, 10);
                        $salary->updateDeductionsComponent($deductionsComponentId, $deductionsTitleTen,
                            $deductionsAmountTen, 10);
                    } else {
                        $salary->createDeductionsComponent($salaryId, $deductionsTitleTen,
                            $deductionsAmountTen, 10);
                    }
                }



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

    public function listOfSalariesOfMonth($salaryMonthId)
    {
        try {
            $salary = new salary();
            $employees = new employees();
            $user = new user();

            $responseListOfEmployeesMonthlySalaries = array();

            $queryListOfEmployeesMonthlySalaries = "select salary_id, employee_id, earnings, deductions,
                number_of_earnings_components, number_of_deductions_components from salary 
                where salary_month_id = $salaryMonthId and is_template = 0 and is_deleted = 0
                order by date_created desc;";
            $resultListOfEmployeesMonthlySalaries = mysqli_query($this->con, $queryListOfEmployeesMonthlySalaries);
            while ($row = mysqli_fetch_array($resultListOfEmployeesMonthlySalaries)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];
                $earnings = $row['earnings'];
                $deductions = $row['deductions'];
                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];

                $userPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $userAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $userSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                if ($userHasImage > 0) {
                    $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = "";
                } else {
                    $userImageLink = "";
                    $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                }

                $jobTitle = $employees->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);

                $earningsTitleOne = "";
                $earningsAmountOne = 0;

                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;

                $earningsTitleThree = "";
                $earningsAmountThree = 0;

                $earningsTitleFour = "";
                $earningsAmountFour = 0;

                $earningsTitleFive = "";
                $earningsAmountFive = 0;

                $earningsTitleSix = "";
                $earningsAmountSix = 0;

                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;

                $earningsTitleEight = "";
                $earningsAmountEight = 0;

                $earningsTitleNine = "";
                $earningsAmountNine = 0;

                $earningsTitleTen = "";
                $earningsAmountTen = 0;

                if ($numberOfEarningsComponent > 0) {
                    $earningsTitleOne = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfEarningsComponent > 1) {
                    $earningsTitleTwo = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfEarningsComponent > 2) {
                    $earningsTitleThree = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfEarningsComponent > 3) {
                    $earningsTitleFour = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfEarningsComponent > 4) {
                    $earningsTitleFive = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfEarningsComponent > 5) {
                    $earningsTitleSix = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfEarningsComponent > 6) {
                    $earningsTitleSeven = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfEarningsComponent > 7) {
                    $earningsTitleEight = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfEarningsComponent > 8) {
                    $earningsTitleNine = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfEarningsComponent > 9) {
                    $earningsTitleTen = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;

                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;

                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;

                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;

                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;

                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;

                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;

                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;

                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;

                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;

                if ($numberOfDeductionsComponent > 0) {
                    $deductionsTitleOne = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfDeductionsComponent > 1) {
                    $deductionsTitleTwo = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfDeductionsComponent > 2) {
                    $deductionsTitleThree = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfDeductionsComponent > 3) {
                    $deductionsTitleFour = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfDeductionsComponent > 4) {
                    $deductionsTitleFive = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfDeductionsComponent > 5) {
                    $deductionsTitleSix = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfDeductionsComponent > 6) {
                    $deductionsTitleSeven = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfDeductionsComponent > 7) {
                    $deductionsTitleEight = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfDeductionsComponent > 8) {
                    $deductionsTitleNine = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfDeductionsComponent > 9) {
                    $deductionsTitleTen = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                array_push($responseListOfEmployeesMonthlySalaries, array(
                    '1' => $salaryId,
                    '2' => $earnings,
                    '3' => $deductions,
                    '4' => $numberOfEarningsComponent,
                    '5' => $numberOfDeductionsComponent,
                    '6' => $userSubAccountType,

                    '7' => $userName,
                    '8' => $userHasImage,
                    '9' => $userImageLink,
                    'a' => $userAbb,
                    'b' => $jobTitle,

                    'c' => $earningsTitleOne,
                    'd' => $earningsAmountOne,

                    'e' => $earningsTitleTwo,
                    'f' => $earningsAmountTwo,

                    'g' => $earningsTitleThree,
                    'h' => $earningsAmountThree,

                    'i' => $earningsTitleFour,
                    'j' => $earningsAmountFour,

                    'k' => $earningsTitleFive,
                    'l' => $earningsAmountFive,

                    'm' => $earningsTitleSix,
                    'n' => $earningsAmountSix,

                    'o' => $earningsTitleSeven,
                    'p' => $earningsAmountSeven,

                    'q' => $earningsTitleEight,
                    'r' => $earningsAmountEight,

                    's' => $earningsTitleNine,
                    't' => $earningsAmountNine,

                    'u' => $earningsTitleTen,
                    'v' => $earningsAmountTen,

                    'w' => $deductionsTitleOne,
                    'x' => $deductionsAmountOne,

                    'y' => $deductionsTitleTwo,
                    'z' => $deductionsAmountTwo,

                    'a1' => $deductionsTitleThree,
                    'a2' => $deductionsAmountThree,

                    'a3' => $deductionsTitleFour,
                    'a4' => $deductionsAmountFour,

                    'a5' => $deductionsTitleFive,
                    'a6' => $deductionsAmountFive,

                    'a7' => $deductionsTitleSix,
                    'a8' => $deductionsAmountSix,

                    'a9' => $deductionsTitleSeven,
                    'b1' => $deductionsAmountSeven,

                    'b2' => $deductionsTitleEight,
                    'b3' => $deductionsAmountEight,

                    'b4' => $deductionsTitleNine,
                    'b5' => $deductionsAmountNine,

                    'b6' => $deductionsTitleTen,
                    'b7' => $deductionsAmountTen
                ));
            }

            if (isset($responseListOfEmployeesMonthlySalaries)) {
                return $responseListOfEmployeesMonthlySalaries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSalariesOfEmployee($employeeId, $isDeleted)
    {
        try {
            $salary = new salary();

            $responseListOfEmployeesMonthlySalaries = array();

            $queryListOfEmployeesMonthlySalaries = "select salary_id, employee_id, earnings, deductions, is_template,
                number_of_earnings_components, number_of_deductions_components, salary_month_id, salary_released
                from salary where employee_id = $employeeId and is_deleted = $isDeleted 
                order by date_created desc;";
            $resultListOfEmployeesMonthlySalaries = mysqli_query($this->con, $queryListOfEmployeesMonthlySalaries);
            while ($row = mysqli_fetch_array($resultListOfEmployeesMonthlySalaries)) {
                $salaryId = $row['salary_id'];
                $isTemplate = $row['is_template'];
                $earnings = $row['earnings'];
                $deductions = $row['deductions'];
                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];
                $salaryReleased = $row['salary_released'];
                if($isTemplate > 0){
                    $forTheMonthOf = "";
                    $dateSalaryReleased = "";
                    $forTheMonthOfAbb = "";
                }else{
                    $salaryMonthId = $row['salary_month_id'];

                    $forTheMonthOf = $salary->getForTheMonthOfFromSalaryMonthId($salaryMonthId);
                    $dateSalaryReleased = $salary->getDateSalaryReleasedFromSalaryMonthId($salaryMonthId);

                    $forTheMonthOfAbb = new DateTime($forTheMonthOf);
                    $forTheMonthOfAbb = $forTheMonthOfAbb->format('M');

                    $forTheMonthOf = new DateTime($forTheMonthOf);
                    $forTheMonthOf = $forTheMonthOf->format('F');

                    $dateSalaryReleased = new DateTime($dateSalaryReleased);
                    $dateSalaryReleased = $dateSalaryReleased->format('jS F l');
                }

                $earningsTitleOne = "";
                $earningsAmountOne = 0;

                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;

                $earningsTitleThree = "";
                $earningsAmountThree = 0;

                $earningsTitleFour = "";
                $earningsAmountFour = 0;

                $earningsTitleFive = "";
                $earningsAmountFive = 0;

                $earningsTitleSix = "";
                $earningsAmountSix = 0;

                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;

                $earningsTitleEight = "";
                $earningsAmountEight = 0;

                $earningsTitleNine = "";
                $earningsAmountNine = 0;

                $earningsTitleTen = "";
                $earningsAmountTen = 0;

                if ($numberOfEarningsComponent > 0) {
                    $earningsTitleOne = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfEarningsComponent > 1) {
                    $earningsTitleTwo = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfEarningsComponent > 2) {
                    $earningsTitleThree = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfEarningsComponent > 3) {
                    $earningsTitleFour = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfEarningsComponent > 4) {
                    $earningsTitleFive = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfEarningsComponent > 5) {
                    $earningsTitleSix = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfEarningsComponent > 6) {
                    $earningsTitleSeven = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfEarningsComponent > 7) {
                    $earningsTitleEight = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfEarningsComponent > 8) {
                    $earningsTitleNine = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfEarningsComponent > 9) {
                    $earningsTitleTen = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;

                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;

                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;

                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;

                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;

                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;

                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;

                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;

                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;

                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;

                if ($numberOfDeductionsComponent > 0) {
                    $deductionsTitleOne = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfDeductionsComponent > 1) {
                    $deductionsTitleTwo = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfDeductionsComponent > 2) {
                    $deductionsTitleThree = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfDeductionsComponent > 3) {
                    $deductionsTitleFour = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfDeductionsComponent > 4) {
                    $deductionsTitleFive = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfDeductionsComponent > 5) {
                    $deductionsTitleSix = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfDeductionsComponent > 6) {
                    $deductionsTitleSeven = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfDeductionsComponent > 7) {
                    $deductionsTitleEight = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfDeductionsComponent > 8) {
                    $deductionsTitleNine = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfDeductionsComponent > 9) {
                    $deductionsTitleTen = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                array_push($responseListOfEmployeesMonthlySalaries, array(
                    '1' => $salaryId,
                    '2' => $earnings,
                    '3' => $deductions,
                    '4' => $numberOfEarningsComponent,
                    '5' => $numberOfDeductionsComponent,
                    '6' => "",

                    '7' => $forTheMonthOf,
                    '8' => $salaryReleased,
                    '9' => "",
                    'a' => $forTheMonthOfAbb,
                    'b' => $dateSalaryReleased,

                    'c' => $earningsTitleOne,
                    'd' => $earningsAmountOne,

                    'e' => $earningsTitleTwo,
                    'f' => $earningsAmountTwo,

                    'g' => $earningsTitleThree,
                    'h' => $earningsAmountThree,

                    'i' => $earningsTitleFour,
                    'j' => $earningsAmountFour,

                    'k' => $earningsTitleFive,
                    'l' => $earningsAmountFive,

                    'm' => $earningsTitleSix,
                    'n' => $earningsAmountSix,

                    'o' => $earningsTitleSeven,
                    'p' => $earningsAmountSeven,

                    'q' => $earningsTitleEight,
                    'r' => $earningsAmountEight,

                    's' => $earningsTitleNine,
                    't' => $earningsAmountNine,

                    'u' => $earningsTitleTen,
                    'v' => $earningsAmountTen,

                    'w' => $deductionsTitleOne,
                    'x' => $deductionsAmountOne,

                    'y' => $deductionsTitleTwo,
                    'z' => $deductionsAmountTwo,

                    'a1' => $deductionsTitleThree,
                    'a2' => $deductionsAmountThree,

                    'a3' => $deductionsTitleFour,
                    'a4' => $deductionsAmountFour,

                    'a5' => $deductionsTitleFive,
                    'a6' => $deductionsAmountFive,

                    'a7' => $deductionsTitleSix,
                    'a8' => $deductionsAmountSix,

                    'a9' => $deductionsTitleSeven,
                    'b1' => $deductionsAmountSeven,

                    'b2' => $deductionsTitleEight,
                    'b3' => $deductionsAmountEight,

                    'b4' => $deductionsTitleNine,
                    'b5' => $deductionsAmountNine,

                    'b6' => $deductionsTitleTen,
                    'b7' => $deductionsAmountTen,

                    'b8' => $isTemplate
                ));
            }

            if (isset($responseListOfEmployeesMonthlySalaries)) {
                return $responseListOfEmployeesMonthlySalaries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeeSalaryTemplates($schoolId, $isDeleted)
    {
        try {
            $salary = new salary();
            $employees = new employees();
            $user = new user();

            $responseListOfEmployeesMonthlySalaries = array();
            $queryListOfEmployeesMonthlySalaries = "select salary_id, employee_id, earnings, deductions,
                number_of_earnings_components, number_of_deductions_components from salary 
                where is_template = 1 and school_id = $schoolId and is_deleted = $isDeleted
                order by date_created desc;";
            $resultListOfEmployeesMonthlySalaries = mysqli_query($this->con, $queryListOfEmployeesMonthlySalaries);
            while ($row = mysqli_fetch_array($resultListOfEmployeesMonthlySalaries)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];
                $earnings = $row['earnings'];
                $deductions = $row['deductions'];
                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];

                $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
                if($employeeIsDeleted > 0){
                    /*Do nothing*/
                }else{
                    $userPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    if ($userHasImage > 0) {
                        $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                        $userAbb = "";
                    } else {
                        $userImageLink = "";
                        $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    $jobTitle = $employees->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);

                    $earningsTitleOne = "";
                    $earningsAmountOne = 0;

                    $earningsTitleTwo = "";
                    $earningsAmountTwo = 0;

                    $earningsTitleThree = "";
                    $earningsAmountThree = 0;

                    $earningsTitleFour = "";
                    $earningsAmountFour = 0;

                    $earningsTitleFive = "";
                    $earningsAmountFive = 0;

                    $earningsTitleSix = "";
                    $earningsAmountSix = 0;

                    $earningsTitleSeven = "";
                    $earningsAmountSeven = 0;

                    $earningsTitleEight = "";
                    $earningsAmountEight = 0;

                    $earningsTitleNine = "";
                    $earningsAmountNine = 0;

                    $earningsTitleTen = "";
                    $earningsAmountTen = 0;

                    $deductionsTitleOne = "";
                    $deductionsAmountOne = 0;

                    $deductionsTitleTwo = "";
                    $deductionsAmountTwo = 0;

                    $deductionsTitleThree = "";
                    $deductionsAmountThree = 0;

                    $deductionsTitleFour = "";
                    $deductionsAmountFour = 0;

                    $deductionsTitleFive = "";
                    $deductionsAmountFive = 0;

                    $deductionsTitleSix = "";
                    $deductionsAmountSix = 0;

                    $deductionsTitleSeven = "";
                    $deductionsAmountSeven = 0;

                    $deductionsTitleEight = "";
                    $deductionsAmountEight = 0;

                    $deductionsTitleNine = "";
                    $deductionsAmountNine = 0;

                    $deductionsTitleTen = "";
                    $deductionsAmountTen = 0;

                    if ($numberOfEarningsComponent > 0) {
                        $earningsTitleOne = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                        $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                    }

                    if ($numberOfEarningsComponent > 1) {
                        $earningsTitleTwo = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                        $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                    }

                    if ($numberOfEarningsComponent > 2) {
                        $earningsTitleThree = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                        $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                    }

                    if ($numberOfEarningsComponent > 3) {
                        $earningsTitleFour = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                        $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                    }

                    if ($numberOfEarningsComponent > 4) {
                        $earningsTitleFive = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                        $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                    }

                    if ($numberOfEarningsComponent > 5) {
                        $earningsTitleSix = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                        $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                    }

                    if ($numberOfEarningsComponent > 6) {
                        $earningsTitleSeven = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                        $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                    }

                    if ($numberOfEarningsComponent > 7) {
                        $earningsTitleEight = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                        $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                    }

                    if ($numberOfEarningsComponent > 8) {
                        $earningsTitleNine = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                        $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                    }

                    if ($numberOfEarningsComponent > 9) {
                        $earningsTitleTen = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                        $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                    }

                    if ($numberOfDeductionsComponent > 0) {
                        $deductionsTitleOne = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                        $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                    }

                    if ($numberOfDeductionsComponent > 1) {
                        $deductionsTitleTwo = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                        $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                    }

                    if ($numberOfDeductionsComponent > 2) {
                        $deductionsTitleThree = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                        $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                    }

                    if ($numberOfDeductionsComponent > 3) {
                        $deductionsTitleFour = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                        $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                    }

                    if ($numberOfDeductionsComponent > 4) {
                        $deductionsTitleFive = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                        $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                    }

                    if ($numberOfDeductionsComponent > 5) {
                        $deductionsTitleSix = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                        $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                    }

                    if ($numberOfDeductionsComponent > 6) {
                        $deductionsTitleSeven = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                        $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                    }

                    if ($numberOfDeductionsComponent > 7) {
                        $deductionsTitleEight = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                        $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                    }

                    if ($numberOfDeductionsComponent > 8) {
                        $deductionsTitleNine = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                        $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                    }

                    if ($numberOfDeductionsComponent > 9) {
                        $deductionsTitleTen = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                        $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                    }

                    array_push($responseListOfEmployeesMonthlySalaries, array(
                        '1' => $salaryId,
                        '2' => $earnings,
                        '3' => $deductions,
                        '4' => $numberOfEarningsComponent,
                        '5' => $numberOfDeductionsComponent,
                        '6' => $userSubAccountType,

                        '7' => $userName,
                        '8' => $userHasImage,
                        '9' => $userImageLink,
                        'a' => $userAbb,
                        'b' => $jobTitle,

                        'c' => $earningsTitleOne,
                        'd' => $earningsAmountOne,

                        'e' => $earningsTitleTwo,
                        'f' => $earningsAmountTwo,

                        'g' => $earningsTitleThree,
                        'h' => $earningsAmountThree,

                        'i' => $earningsTitleFour,
                        'j' => $earningsAmountFour,

                        'k' => $earningsTitleFive,
                        'l' => $earningsAmountFive,

                        'm' => $earningsTitleSix,
                        'n' => $earningsAmountSix,

                        'o' => $earningsTitleSeven,
                        'p' => $earningsAmountSeven,

                        'q' => $earningsTitleEight,
                        'r' => $earningsAmountEight,

                        's' => $earningsTitleNine,
                        't' => $earningsAmountNine,

                        'u' => $earningsTitleTen,
                        'v' => $earningsAmountTen,

                        'w' => $deductionsTitleOne,
                        'x' => $deductionsAmountOne,

                        'y' => $deductionsTitleTwo,
                        'z' => $deductionsAmountTwo,

                        'a1' => $deductionsTitleThree,
                        'a2' => $deductionsAmountThree,

                        'a3' => $deductionsTitleFour,
                        'a4' => $deductionsAmountFour,

                        'a5' => $deductionsTitleFive,
                        'a6' => $deductionsAmountFive,

                        'a7' => $deductionsTitleSix,
                        'a8' => $deductionsAmountSix,

                        'a9' => $deductionsTitleSeven,
                        'b1' => $deductionsAmountSeven,

                        'b2' => $deductionsTitleEight,
                        'b3' => $deductionsAmountEight,

                        'b4' => $deductionsTitleNine,
                        'b5' => $deductionsAmountNine,

                        'b6' => $deductionsTitleTen,
                        'b7' => $deductionsAmountTen,

                        'b8' => 1
                    ));
                }
            }

            if (isset($responseListOfEmployeesMonthlySalaries)) {
                return $responseListOfEmployeesMonthlySalaries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMonthsOfSalary($schoolId)
    {
        try {
            $salary = new salary();

            $responseListOfMonthlySalaries = array();

            $queryListOfMonthlySalaries = "select for_the_month_of, is_uploaded, is_released, date_salary_released
                ,salary_month_id from salary_month where school_id = $schoolId order by date_created desc;";
            $resultListOfMonthlySalaries = mysqli_query($this->con, $queryListOfMonthlySalaries);
            while ($row = mysqli_fetch_array($resultListOfMonthlySalaries)) {
                $salaryMonthId = $row['salary_month_id'];
                $forTheMonthOf = $row['for_the_month_of'];
                $isUpload = $row['is_uploaded'];
                $isReleased = $row['is_released'];
                $dateSalaryReleased = $row['date_salary_released'];

                $forTheMonthOfAbb = new DateTime($forTheMonthOf);
                $forTheMonthOfAbb = $forTheMonthOfAbb->format('M');

                $forTheMonthOf = new DateTime($forTheMonthOf);
                $forTheMonthOf = $forTheMonthOf->format('F, Y');

                $dateSalaryReleased = new DateTime($dateSalaryReleased);
                $dateSalaryReleased = $dateSalaryReleased->format('jS F l');

                $totalNumberOfEmployees = $salary->getTotalNumberOfEmployeesFromSalaryMonthId($salaryMonthId);
                $totalNumberOfSalaryUploadedEmployees = $salary->getTotalNumberOfSalaryUploadedEmployeesFromSalaryMonthId($salaryMonthId);

                array_push($responseListOfMonthlySalaries, array(
                    '1' => $salaryMonthId,
                    '2' => $forTheMonthOf,
                    '3' => $isUpload,
                    '4' => $isReleased,
                    '5' => $dateSalaryReleased,
                    '6' => $forTheMonthOfAbb,

                    '7' => $totalNumberOfEmployees,
                    '8' => $totalNumberOfSalaryUploadedEmployees
                ));
            }

            if (isset($responseListOfMonthlySalaries)) {
                return $responseListOfMonthlySalaries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function downloadSalariesTemplate($schoolId)
    {
        try {
            $salary = new salary();
            $employees = new employees();
            $user = new user();
            $school = new school();

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $isDeleted = 0;
            $iterator = 0;
            $responseListOfEmployeesPackageSalaries = array();
            $queryListOfEmployeesPackageSalaries = "select salary_id, employee_id, earnings, deductions,
                number_of_earnings_components, number_of_deductions_components from salary 
                where is_template = 1 and school_id = $schoolId and is_deleted = $isDeleted
                order by date_created desc;";
            $resultListOfEmployeesPackageSalaries = mysqli_query($this->con, $queryListOfEmployeesPackageSalaries);
            while ($row = mysqli_fetch_array($resultListOfEmployeesPackageSalaries)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];
                $earnings = $row['earnings'];
                $deductions = $row['deductions'];
                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];

                $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
                if($employeeIsDeleted > 0){
                    /*Do nothing*/
                }else{
                    $iterator++;
                    $userPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $jobTitle = $employees->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,
                        $userSubAccountType);

                    $earningsTitleOne = "";
                    $earningsAmountOne = 0;

                    $earningsTitleTwo = "";
                    $earningsAmountTwo = 0;

                    $earningsTitleThree = "";
                    $earningsAmountThree = 0;

                    $earningsTitleFour = "";
                    $earningsAmountFour = 0;

                    $earningsTitleFive = "";
                    $earningsAmountFive = 0;

                    $earningsTitleSix = "";
                    $earningsAmountSix = 0;

                    $earningsTitleSeven = "";
                    $earningsAmountSeven = 0;

                    $earningsTitleEight = "";
                    $earningsAmountEight = 0;

                    $earningsTitleNine = "";
                    $earningsAmountNine = 0;

                    $earningsTitleTen = "";
                    $earningsAmountTen = 0;

                    $deductionsTitleOne = "";
                    $deductionsAmountOne = 0;

                    $deductionsTitleTwo = "";
                    $deductionsAmountTwo = 0;

                    $deductionsTitleThree = "";
                    $deductionsAmountThree = 0;

                    $deductionsTitleFour = "";
                    $deductionsAmountFour = 0;

                    $deductionsTitleFive = "";
                    $deductionsAmountFive = 0;

                    $deductionsTitleSix = "";
                    $deductionsAmountSix = 0;

                    $deductionsTitleSeven = "";
                    $deductionsAmountSeven = 0;

                    $deductionsTitleEight = "";
                    $deductionsAmountEight = 0;

                    $deductionsTitleNine = "";
                    $deductionsAmountNine = 0;

                    $deductionsTitleTen = "";
                    $deductionsAmountTen = 0;

                    if ($numberOfEarningsComponent > 0) {
                        $earningsTitleOne = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                        $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                    }

                    if ($numberOfEarningsComponent > 1) {
                        $earningsTitleTwo = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                        $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                    }

                    if ($numberOfEarningsComponent > 2) {
                        $earningsTitleThree = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                        $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                    }

                    if ($numberOfEarningsComponent > 3) {
                        $earningsTitleFour = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                        $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                    }

                    if ($numberOfEarningsComponent > 4) {
                        $earningsTitleFive = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                        $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                    }

                    if ($numberOfEarningsComponent > 5) {
                        $earningsTitleSix = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                        $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                    }

                    if ($numberOfEarningsComponent > 6) {
                        $earningsTitleSeven = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                        $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                    }

                    if ($numberOfEarningsComponent > 7) {
                        $earningsTitleEight = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                        $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                    }

                    if ($numberOfEarningsComponent > 8) {
                        $earningsTitleNine = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                        $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                    }

                    if ($numberOfEarningsComponent > 9) {
                        $earningsTitleTen = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                        $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                    }

                    if ($numberOfDeductionsComponent > 0) {
                        $deductionsTitleOne = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                        $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                    }

                    if ($numberOfDeductionsComponent > 1) {
                        $deductionsTitleTwo = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                        $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                    }

                    if ($numberOfDeductionsComponent > 2) {
                        $deductionsTitleThree = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                        $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                    }

                    if ($numberOfDeductionsComponent > 3) {
                        $deductionsTitleFour = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                        $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                    }

                    if ($numberOfDeductionsComponent > 4) {
                        $deductionsTitleFive = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                        $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                    }

                    if ($numberOfDeductionsComponent > 5) {
                        $deductionsTitleSix = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                        $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                    }

                    if ($numberOfDeductionsComponent > 6) {
                        $deductionsTitleSeven = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                        $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                    }

                    if ($numberOfDeductionsComponent > 7) {
                        $deductionsTitleEight = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                        $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                    }

                    if ($numberOfDeductionsComponent > 8) {
                        $deductionsTitleNine = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                        $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                    }

                    if ($numberOfDeductionsComponent > 9) {
                        $deductionsTitleTen = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                        $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                    }

                    $total = $earnings - $deductions;
                    
                    array_push($responseListOfEmployeesPackageSalaries, array(
                        'No' => $iterator,
                        'Name' => $userName,
                        'Job Title' => $jobTitle,
                        'Internal Id' => $salaryId,
                        
                        'Total' => $total,
                        'Earnings' => $earnings,
                        'Deductions' => $deductions,
                        
                        'Number of earnings components' => $numberOfEarningsComponent,
                        'Number of deductions components' => $numberOfDeductionsComponent,
                        
                        'Earnings one title' => $earningsTitleOne,
                        'Earnings one amount' => $earningsAmountOne,

                        'Earnings two title' => $earningsTitleTwo,
                        'Earnings two amount' => $earningsAmountTwo,

                        'Earnings three title' => $earningsTitleThree,
                        'Earnings three amount' => $earningsAmountThree,

                        'Earnings four title' => $earningsTitleFour,
                        'Earnings four amount' => $earningsAmountFour,

                        'Earnings five title' => $earningsTitleFive,
                        'Earnings five amount' => $earningsAmountFive,

                        'Earnings six title' => $earningsTitleSix,
                        'Earnings six amount' => $earningsAmountSix,

                        'Earnings seven title' => $earningsTitleSeven,
                        'Earnings seven amount' => $earningsAmountSeven,

                        'Earnings eight title' => $earningsTitleEight,
                        'Earnings eight amount' => $earningsAmountEight,

                        'Earnings nine title' => $earningsTitleNine,
                        'Earnings nine amount' => $earningsAmountNine,

                        'Earnings ten title' => $earningsTitleTen,
                        'Earnings ten amount' => $earningsAmountTen,

                        'Deductions one title' => $deductionsTitleOne,
                        'Deductions one amount' => $deductionsAmountOne,

                        'Deductions two title' => $deductionsTitleTwo,
                        'Deductions two amount' => $deductionsAmountTwo,

                        'Deductions three title' => $deductionsTitleThree,
                        'Deductions three amount' => $deductionsAmountThree,

                        'Deductions four title' => $deductionsTitleFour,
                        'Deductions four amount' => $deductionsAmountFour,

                        'Deductions five title' => $deductionsTitleFive,
                        'Deductions five amount' => $deductionsAmountFive,

                        'Deductions six title' => $deductionsTitleSix,
                        'Deductions six amount' => $deductionsAmountSix,

                        'Deductions seven title' => $deductionsTitleSeven,
                        'Deductions seven amount' => $deductionsAmountSeven,

                        'Deductions eight title' => $deductionsTitleEight,
                        'Deductions eight amount' => $deductionsAmountEight,

                        'Deductions nine title' => $deductionsTitleNine,
                        'Deductions nine amount' => $deductionsAmountNine,

                        'Deductions ten title' => $deductionsTitleTen,
                        'Deductions ten amount' => $deductionsAmountTen
                    ));
                }
            }

            if (isset($responseListOfEmployeesPackageSalaries)) {
                function cleanData(&$str)
                {
                    /*if ($str == 't') $str = 'TRUE';
                    if ($str == 'f') $str = 'FALSE';
                    if (preg_match("/^0/", $str) || preg_match("/^\+?\d{8,}$/", $str)
                        || preg_match("/^\d{4}.\d{1,2}.\d{1,2}/", $str)) {
                        $str = "'$str";
                    }
                    if (strstr($str, '"')) $str = '"' . str_replace('"', '""', $str) . '"';*/
                }

                // filename for download
                $filename = "aya_" . $schoolTitle . "_employees_salary_package_list_at_" . date('d/m/Y') . ".csv";
                $filename = preg_replace('/\s+/', '_', $filename);

                header("Content-Disposition: attachment; filename=\"$filename\"");
                header("Content-Type: text/csv");

                $out = fopen("php://output", 'w');

                $flag = false;
                foreach ($responseListOfEmployeesPackageSalaries as $row) {
                    if (!$flag) {
                        // display field/column names as first row
                        fputcsv($out, array_keys($row), ',', '"');
                        $flag = true;
                    }
                    array_walk($row, __NAMESPACE__ . '\cleanData');
                    fputcsv($out, array_values($row), ',', '"');
                }

                fclose($out);
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function uploadSalariesTemplate($salaryMonthId)
    {

    }


    public function downloadAllSchoolSalaries($schoolId)
    {

    }

    public function downloadMonthlySalaries($salaryMonthId)
    {

    }

    private function getTotalNumberOfEmployeesFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_id FROM salary WHERE salary_month_id = ?;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSalaryUploadedEmployeesFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_id FROM salary WHERE salary_month_id = ? AND earnings > 0;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createEarningsComponent($salaryId, $earningsTitle, $earningsAmount, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO salary_earnings_component (salary_id, title, amount, 
            component_number, date_created) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("isiis", $salaryId, $earningsTitle, $earningsAmount, $componentNumber,
                $dateCreated);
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

    private function createDeductionsComponent($salaryId, $deductionsTitle,
                                               $deductionsAmount, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO salary_deductions_component (salary_id, title, amount, 
            component_number, date_created) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("isiis", $salaryId, $deductionsTitle, $deductionsAmount, $componentNumber,
                $dateCreated);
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

    private function checkIfEarningComponentExists($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_earnings_component_id FROM salary_earnings_component
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user does not exist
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

    private function checkIfDeductionComponentExists($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_deductions_component_id FROM salary_deductions_component
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user does not exist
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

    private function getSalaryEarningsComponentIdFromSalaryEarningsIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_earnings_component_id FROM salary_earnings_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryEarningsComponentId);
                $stmt->fetch();
                $stmt->close();
                return $salaryEarningsComponentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSalaryDeductionsComponentIdFromSalaryDeductionsIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_deductions_component_id FROM salary_deductions_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryDeductionsComponentId);
                $stmt->fetch();
                $stmt->close();
                return $salaryDeductionsComponentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateEarningsComponent($earningsComponentId, $earningsTitleOne, $earningsAmountOne, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary_earnings_component SET title = ?,amount = ?,component_number = ? 
                                            ,date_created = ? WHERE salary_earnings_component.salary_earnings_component_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sdisi", $earningsTitleOne, $earningsAmountOne, $componentNumber,
                $dateModified, $earningsComponentId);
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

    private function updateDeductionsComponent($deductionsComponentId, $deductionsTitleOne, $deductionsAmountOne, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary_deductions_component SET title = ?,amount = ?,component_number = ? 
                                            ,date_created = ? WHERE salary_deductions_component.salary_deductions_component_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sdisi", $deductionsTitleOne, $deductionsAmountOne, $componentNumber,
                $dateModified, $deductionsComponentId);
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

    private function getSalaryReleasedFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_released FROM salary WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryReleased);
                $stmt->fetch();
                $stmt->close();
                return $salaryReleased;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsTemplateFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_template FROM salary WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($isTemplate);
                $stmt->fetch();
                $stmt->close();
                return $isTemplate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM salary_earnings_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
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

    private function getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT amount FROM salary_earnings_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->bind_result($amount);
                $stmt->fetch();
                $stmt->close();
                return $amount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM salary_deductions_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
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

    private function getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, $componentNumber)
    {
        try {
            $stmt = $this->con->prepare("SELECT amount FROM salary_deductions_component 
            WHERE salary_id = ? AND component_number = ?;");
            $stmt->bind_param("ii", $salaryId, $componentNumber);
            if ($stmt->execute()) {
                $stmt->bind_result($amount);
                $stmt->fetch();
                $stmt->close();
                return $amount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getForTheMonthOfFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT for_the_month_of FROM salary_month 
            WHERE salary_month_id = ?;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->bind_result($forTheMonthOf);
                $stmt->fetch();
                $stmt->close();
                return $forTheMonthOf;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateSalaryReleasedFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_salary_released FROM salary_month 
            WHERE salary_month_id = ?;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateSalaryReleased);
                $stmt->fetch();
                $stmt->close();
                return $dateSalaryReleased;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function releaseSalary($salaryMonthId,$schoolId,
                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $salary = new salary();
            $isReleased = 1;
            $isUploaded = $salary->getIsUploadedFromSalaryMonthId($salaryMonthId);

            if ($isUploaded > 0) {
                if ($salary->setIsReleasedFromSalaryMonthId($isReleased, $salaryMonthId)) {
                    $salary->notifySalarySent($salaryMonthId,$schoolId,true,
                        $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function notifySalarySent($salaryMonthId,$schoolId,$createCashFlowEntry,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $salary = new salary();
            $employees = new employees();
            $school = new school();
            $cashFlow = new cashFlow();
            $user = new user();

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $forTheMonthOf = $salary->getForTheMonthOfFromSalaryMonthId($salaryMonthId);

            $forTheMonthOfYear = new DateTime($forTheMonthOf);
            $forTheMonthOfYear = $forTheMonthOfYear->format('F, Y');

            $forTheMonthOf = new DateTime($forTheMonthOf);
            $forTheMonthOf = $forTheMonthOf->format('F');

            $todayDate = getTodayDate();
            $firstDayOfMonthDate = new DateTime($todayDate);
            $firstDayOfMonthDate->modify('first day of this month');
            $firstDayOfMonthDate = $firstDayOfMonthDate->format("Y-m-d");

            if($createCashFlowEntry){
                $cashFlowMonthlyId = $cashFlow->getCashFlowMonthlyIdFromSchoolIdAndFirstMonth($schoolId, $firstDayOfMonthDate);
            }else{
                $cashFlowMonthlyId = 0;
            }

            $querySalaryEmployees = "SELECT salary_id, employee_id,
                number_of_earnings_components, number_of_deductions_components,earnings,deductions
                FROM salary where salary_month_id = $salaryMonthId and is_deleted = 0 and is_template = 0 
                and salary_released = 0 ORDER BY date_created ASC;";
            $resultSalaryEmployees = mysqli_query($this->con, $querySalaryEmployees);
            while ($row = mysqli_fetch_array($resultSalaryEmployees)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];

                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];

                $earnings = $row['earnings'];
                $deductions = $row['deductions'];

                $amount = $earnings - $deductions;

                if($createCashFlowEntry){
                    $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $employeeUserName = $user->getOfficialUserName($employeeUserPrimeId,$employeeUserAccountId,
                        $employeeUserSubAccountType);

                    $cashFlowTitle = $employeeUserName." - Salary for ".$forTheMonthOfYear;
                    $cashFlow->createCashFlowSalary($cashFlowMonthlyId, $cashFlowTitle, $userPrimeId,
                        $userAccountId, $userSubAccountType, $salaryId, $amount);
                }

                if($salary->setSalaryReleasedFromSalaryId(1,$salaryId)){
                    $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
                    if ($employeeIsDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $salary->sendSalaryNotificationToEmployee($salaryId,$employeeId,
                            $numberOfEarningsComponent, $numberOfDeductionsComponent,
                            $forTheMonthOf, $schoolTitle, $schoolId);
                    }
                }
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfSalaryPackageChanges($salaryId, $schoolId, $earningsAmountOne,
                                                          $earningsAmountTwo, $earningsAmountThree, $earningsAmountFour,
                                                          $earningsAmountFive, $earningsAmountSix, $earningsAmountSeven,
                                                          $earningsAmountEight,$earningsAmountNine, $earningsAmountTen,
                                                          $deductionsAmountOne, $deductionsAmountTwo, $deductionsAmountThree,
                                                          $deductionsAmountFour,$deductionsAmountFive, $deductionsAmountSix,
                                                          $deductionsAmountSeven, $deductionsAmountEight,$deductionsAmountNine,
                                                          $deductionsAmountTen)
    {
        try {
            $salary = new salary();
            $school = new school();

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $employeeId = $salary->getEmployeeIdFromSalaryId($salaryId);


            $salary->sendSalaryPackageChangeNotificationToEmployee($employeeId, $schoolTitle, $schoolId, $earningsAmountOne,
                $earningsAmountTwo, $earningsAmountThree, $earningsAmountFour,
                $earningsAmountFive, $earningsAmountSix, $earningsAmountSeven,
                $earningsAmountEight,$earningsAmountNine, $earningsAmountTen,
                $deductionsAmountOne, $deductionsAmountTwo, $deductionsAmountThree,
                $deductionsAmountFour,$deductionsAmountFive, $deductionsAmountSix,
                $deductionsAmountSeven, $deductionsAmountEight,$deductionsAmountNine,
                $deductionsAmountTen);

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfSalaryChanges($salaryId, $schoolId, $earningsAmountOne, $earningsAmountTwo,
                                                   $earningsAmountThree, $earningsAmountFour, $earningsAmountFive,
                                                   $earningsAmountSix, $earningsAmountSeven, $earningsAmountEight,
                                                   $earningsAmountNine, $earningsAmountTen, $deductionsAmountOne,
                                                   $deductionsAmountTwo, $deductionsAmountThree, $deductionsAmountFour,
                                                   $deductionsAmountFive, $deductionsAmountSix, $deductionsAmountSeven,
                                                   $deductionsAmountEight,$deductionsAmountNine, $deductionsAmountTen)
    {
        try {
            $salary = new salary();
            $employees = new employees();
            $user = new user();
            $school = new school();

            $salaryMonthId = $salary->getSalaryMonthIdFromSalaryId($salaryId);
            $employeeId = $salary->getEmployeeIdFromSalaryId($salaryId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $forTheMonthOf = $salary->getForTheMonthOfFromSalaryMonthId($salaryMonthId);

            $forTheMonthOf = new DateTime($forTheMonthOf);
            $forTheMonthOf = $forTheMonthOf->format('F, Y');

            $lines = array();

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            $typeId = "salary_changes";
            $userIsPrime = true;

            $earnings = $earningsAmountOne + $earningsAmountTwo + $earningsAmountThree + $earningsAmountFour + $earningsAmountFive +
                $earningsAmountSix + $earningsAmountSeven + $earningsAmountEight + $earningsAmountNine + $earningsAmountTen;

            $deductions = $deductionsAmountOne + $deductionsAmountTwo + $deductionsAmountThree + $deductionsAmountFour + $deductionsAmountFive +
                $deductionsAmountSix + $deductionsAmountSeven + $deductionsAmountEight + $deductionsAmountNine + $deductionsAmountTen;

            $totalSalary = $earnings - $deductions + 0;

            setlocale(LC_MONETARY, 'en_IN');

            $totalSalary = money_format('%!i', $totalSalary);
            $earnings = money_format('%!i', $earnings);
            $deductions = money_format('%!i', $deductions);

            $contentTitle = "Salary for the month of ".$forTheMonthOf." has been changed. Total salary now is "
                .$totalSalary." Rs - Salary changed";
            $contentText = "";

            $lines[0] = "Title - " . $contentTitle;
            $lines[1] = "Total amount - " . $totalSalary . " Rs";
            $lines[2] = "Earnings - " . $earnings . " Rs";
            $lines[3] = "Deductions - " . $deductions . " Rs";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $salary->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $employeeUserId, $userIsPrime,
                $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    public function salaryManager()
    {
        /* Run on the First of every month*/
        try {
            $salary = new salary();
            $todayDate = getTodayDate();

            $firstDayOfMonthDate = new DateTime($todayDate);
            $firstDayOfMonthDate->modify('first day of this month');
            $firstDayOfMonthDate = $firstDayOfMonthDate->format("Y-m-d");

            $queryListOfClients = "SELECT school_id FROM subscription_clients WHERE is_active = 1 
            ORDER BY date_created DESC;";
            $resultListOfClients = mysqli_query($this->con, $queryListOfClients);
            while ($row = mysqli_fetch_array($resultListOfClients)) {
                $schoolId = $row['school_id'];
                if ($salary->checkIfSalaryMonthExistsForCurrentMonth($schoolId, $firstDayOfMonthDate)) {
                    $salaryMonthId = $salary->getSalaryMonthIdFromMonthAndSchoolId($firstDayOfMonthDate, $schoolId);
                    $salary->updateSalaryMonth($salaryMonthId, $schoolId);
                } else {
                    /*Create*/
                    $salary->createSalaryMonth($schoolId, $firstDayOfMonthDate);
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function checkIfSalaryMonthExistsForCurrentMonth($schoolId, $firstDayOfMonthDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_month_id FROM salary_month WHERE school_id = ? AND 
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

    private function getSalaryMonthIdFromMonthAndSchoolId($firstDayOfMonthDate, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_month_id FROM salary_month
            WHERE for_the_month_of = ? AND school_id = ?;");
            $stmt->bind_param("i", $firstDayOfMonthDate, $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeSupervisorId);
                $stmt->fetch();
                $stmt->close();
                return $employeeSupervisorId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createSalaryMonth($schoolId, $firstDayOfMonthDate)
    {
        try {
            $subscription = new subscription();
            $employees = new employees();
            $salary = new salary();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserAccountType = "SchoolAdmin";

            $stmt = $this->con->prepare("INSERT INTO salary_month (school_id, for_the_month_of, is_uploaded, 
            is_released, created_by_user_account_id, created_by_user_account_type,
            date_created,date_modified,date_salary_released) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isUploaded = 0;
            $isReleased = 0;
            $stmt->bind_param("isiiissss", $schoolId, $firstDayOfMonthDate, $isUploaded, $isReleased,
                $schoolAdminId, $schoolAdminUserAccountType, $dateCreated, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $salaryMonthId = mysqli_insert_id($this->con);
                $stmt->close();
                $isDeleted = 0;
                $isTemplate = 1;
                $queryListOfEmployees = "SELECT employee_id, salary_id, earnings, deductions, 
                number_of_earnings_components, number_of_deductions_components
                FROM salary where is_deleted = $isDeleted and school_id = $schoolId 
                and is_template = $isTemplate ORDER BY date_created DESC;";
                $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                    $employeeId = $row['employee_id'];
                    $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
                    if ($employeeIsDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        if ($salary->checkIfEmployeeSalaryTemplateExists($employeeId)) {
                            $salary->createEmployeeMonthlySalaryThroughTemplate($employeeId, $salaryMonthId, $schoolId);
                        } else {
                            $numberOfEarningsComponents = 0;
                            $numberOfDeductionsComponents = 0;
                            $earningsTitleOne = "";
                            $earningsTitleTwo = "";
                            $earningsTitleThree = "";
                            $earningsTitleFour = "";
                            $earningsTitleFive = "";
                            $earningsTitleSix = "";
                            $earningsTitleSeven = "";
                            $earningsTitleEight = "";
                            $earningsTitleNine = "";
                            $earningsTitleTen = "";

                            $deductionsTitleOne = "";
                            $deductionsTitleTwo = "";
                            $deductionsTitleThree = "";
                            $deductionsTitleFour = "";
                            $deductionsTitleFive = "";
                            $deductionsTitleSix = "";
                            $deductionsTitleSeven = "";
                            $deductionsTitleEight = "";
                            $deductionsTitleNine = "";
                            $deductionsTitleTen = "";

                            $earningsAmountOne = 0;
                            $earningsAmountTwo = 0;
                            $earningsAmountThree = 0;
                            $earningsAmountFour = 0;
                            $earningsAmountFive = 0;
                            $earningsAmountSix = 0;
                            $earningsAmountSeven = 0;
                            $earningsAmountEight = 0;
                            $earningsAmountNine = 0;
                            $earningsAmountTen = 0;

                            $deductionsAmountOne = 0;
                            $deductionsAmountTwo = 0;
                            $deductionsAmountThree = 0;
                            $deductionsAmountFour = 0;
                            $deductionsAmountFive = 0;
                            $deductionsAmountSix = 0;
                            $deductionsAmountSeven = 0;
                            $deductionsAmountEight = 0;
                            $deductionsAmountNine = 0;
                            $deductionsAmountTen = 0;

                            $isUploaded = 0;

                            $salary->setIsUploadedFromSalaryMonthId($isUploaded, $salaryMonthId);

                            $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                                $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                                $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                                $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                                $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                                $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                                $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                                $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                                $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                                $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                                $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                                $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                                0, $schoolId);
                        }
                    }
                }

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

    public function createBlankEmployeeSalaryTemplate($schoolId, $employeeId){
        try {
            $salary = new salary();

            $numberOfEarningsComponents = 0;
            $numberOfDeductionsComponents = 0;
            $earningsTitleOne = "";
            $earningsTitleTwo = "";
            $earningsTitleThree = "";
            $earningsTitleFour = "";
            $earningsTitleFive = "";
            $earningsTitleSix = "";
            $earningsTitleSeven = "";
            $earningsTitleEight = "";
            $earningsTitleNine = "";
            $earningsTitleTen = "";

            $deductionsTitleOne = "";
            $deductionsTitleTwo = "";
            $deductionsTitleThree = "";
            $deductionsTitleFour = "";
            $deductionsTitleFive = "";
            $deductionsTitleSix = "";
            $deductionsTitleSeven = "";
            $deductionsTitleEight = "";
            $deductionsTitleNine = "";
            $deductionsTitleTen = "";

            $earningsAmountOne = 0;
            $earningsAmountTwo = 0;
            $earningsAmountThree = 0;
            $earningsAmountFour = 0;
            $earningsAmountFive = 0;
            $earningsAmountSix = 0;
            $earningsAmountSeven = 0;
            $earningsAmountEight = 0;
            $earningsAmountNine = 0;
            $earningsAmountTen = 0;

            $deductionsAmountOne = 0;
            $deductionsAmountTwo = 0;
            $deductionsAmountThree = 0;
            $deductionsAmountFour = 0;
            $deductionsAmountFive = 0;
            $deductionsAmountSix = 0;
            $deductionsAmountSeven = 0;
            $deductionsAmountEight = 0;
            $deductionsAmountNine = 0;
            $deductionsAmountTen = 0;

            $salaryMonthId = null;

            $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                1, $schoolId);

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateSalaryMonth($salaryMonthId, $schoolId)
    {
        try {
            $salary = new salary();
            $employees = new employees();

            $querySalaryEmployees = "SELECT salary_id, employee_id,
                number_of_earnings_components, number_of_deductions_components
                FROM salary where salary_month_id = $salaryMonthId and is_deleted = 0 and is_template = 0 
                and salary_released = 0 ORDER BY date_created ASC;";
            $resultSalaryEmployees = mysqli_query($this->con, $querySalaryEmployees);
            while ($row = mysqli_fetch_array($resultSalaryEmployees)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];
                
                $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
                if ($employeeIsDeleted > 0) {
                    $salary->setIsDeletedFromSalaryId(1,$salaryId);
                } 
            }

            $querySchoolEmployees = "SELECT employee_id FROM employees where school_id = $schoolId 
            and is_deleted = 0 ORDER BY date_created ASC;";
            $resultSchoolEmployees = mysqli_query($this->con, $querySchoolEmployees);
            while ($row = mysqli_fetch_array($resultSchoolEmployees)) {
                $employeeId = $row['employee_id'];
                if($salary->checkIfEmployeeExistsNonDeletedInSalaryMonthlyId($employeeId,$salaryMonthId)){
                    /*Do nothing*/
                }else{
                    if ($salary->checkIfEmployeeSalaryTemplateExists($employeeId)) {
                        $salary->createEmployeeMonthlySalaryThroughTemplate($employeeId, $salaryMonthId, $schoolId);
                    } else {
                        $numberOfEarningsComponents = 0;
                        $numberOfDeductionsComponents = 0;
                        $earningsTitleOne = "";
                        $earningsTitleTwo = "";
                        $earningsTitleThree = "";
                        $earningsTitleFour = "";
                        $earningsTitleFive = "";
                        $earningsTitleSix = "";
                        $earningsTitleSeven = "";
                        $earningsTitleEight = "";
                        $earningsTitleNine = "";
                        $earningsTitleTen = "";

                        $deductionsTitleOne = "";
                        $deductionsTitleTwo = "";
                        $deductionsTitleThree = "";
                        $deductionsTitleFour = "";
                        $deductionsTitleFive = "";
                        $deductionsTitleSix = "";
                        $deductionsTitleSeven = "";
                        $deductionsTitleEight = "";
                        $deductionsTitleNine = "";
                        $deductionsTitleTen = "";

                        $earningsAmountOne = 0;
                        $earningsAmountTwo = 0;
                        $earningsAmountThree = 0;
                        $earningsAmountFour = 0;
                        $earningsAmountFive = 0;
                        $earningsAmountSix = 0;
                        $earningsAmountSeven = 0;
                        $earningsAmountEight = 0;
                        $earningsAmountNine = 0;
                        $earningsAmountTen = 0;

                        $deductionsAmountOne = 0;
                        $deductionsAmountTwo = 0;
                        $deductionsAmountThree = 0;
                        $deductionsAmountFour = 0;
                        $deductionsAmountFive = 0;
                        $deductionsAmountSix = 0;
                        $deductionsAmountSeven = 0;
                        $deductionsAmountEight = 0;
                        $deductionsAmountNine = 0;
                        $deductionsAmountTen = 0;

                        $isUploaded = 0;

                        $salary->setIsUploadedFromSalaryMonthId($isUploaded, $salaryMonthId);

                        $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                            $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                            $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                            $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                            $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                            $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                            $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                            $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                            $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                            $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                            $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                            $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                            0, $schoolId);
                    }
                }
            }

            $isUploaded = $salary->getIsUploadedFromSalaryMonthId($salaryMonthId);
            if($isUploaded > 0){
                /*Do nothing*/
            }else if($salary->checkIfAllSalariesOfMonthAreUploaded($salaryMonthId)){
                $isUploaded = 1;
                $salary->setIsUploadedFromSalaryMonthId($isUploaded,$salaryMonthId);
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfEmployeeSalaryTemplateExists($employeeId)
    {
        try {
            $isDeleted = 0;
            $isTemplate = 1;
            $stmt = $this->con->prepare("SELECT employee_id FROM salary WHERE employee_id = ? AND 
            is_template = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $isTemplate, $isDeleted);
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

    public function createEmployeeMonthlySalaryThroughTemplate($employeeId, $salaryMonthId, $schoolId)
    {
        try {
            $salary = new salary();

            $queryEmployeeSalaryTemplate = "SELECT salary_id,
            number_of_earnings_components, number_of_deductions_components
            FROM salary where employee_id =  $employeeId and is_template = 1 and is_deleted = 0 
            ORDER BY date_created DESC limit 1;";
            $resultEmployeeSalaryTemplate = mysqli_query($this->con, $queryEmployeeSalaryTemplate);
            while ($row = mysqli_fetch_array($resultEmployeeSalaryTemplate)) {
                $salaryId = $row['salary_id'];
                $numberOfEarningsComponents = $row['number_of_earnings_components'];
                $numberOfDeductionsComponents = $row['number_of_deductions_components'];

                $earningsTitleOne = "";
                $earningsAmountOne = 0;

                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;

                $earningsTitleThree = "";
                $earningsAmountThree = 0;

                $earningsTitleFour = "";
                $earningsAmountFour = 0;

                $earningsTitleFive = "";
                $earningsAmountFive = 0;

                $earningsTitleSix = "";
                $earningsAmountSix = 0;

                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;

                $earningsTitleEight = "";
                $earningsAmountEight = 0;

                $earningsTitleNine = "";
                $earningsAmountNine = 0;

                $earningsTitleTen = "";
                $earningsAmountTen = 0;

                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;

                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;

                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;

                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;

                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;

                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;

                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;

                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;

                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;

                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;

                $iterator = 0;
                $queryEmployeeEarnings = "SELECT title, amount
                FROM salary_earnings_component where salary_id = $salaryId 
                ORDER BY component_number ASC;";
                $resultEmployeeEarnings = mysqli_query($this->con, $queryEmployeeEarnings);
                while ($row = mysqli_fetch_array($resultEmployeeEarnings)) {
                    $title = $row['title'];
                    $amount = $row['amount'];

                    $iterator++;
                    if ($numberOfEarningsComponents >= $iterator) {
                        if ($iterator == 1) {
                            $earningsTitleOne = $title;
                            $earningsAmountOne = $amount;
                        } else if ($iterator == 2) {
                            $earningsTitleTwo = $title;
                            $earningsAmountTwo = $amount;
                        } else if ($iterator == 3) {
                            $earningsTitleThree = $title;
                            $earningsAmountThree = $amount;
                        } else if ($iterator == 4) {
                            $earningsTitleFour = $title;
                            $earningsAmountFour = $amount;
                        } else if ($iterator == 5) {
                            $earningsTitleFive = $title;
                            $earningsAmountFive = $amount;
                        } else if ($iterator == 6) {
                            $earningsTitleSix = $title;
                            $earningsAmountSix = $amount;
                        } else if ($iterator == 7) {
                            $earningsTitleSeven = $title;
                            $earningsAmountSeven = $amount;
                        } else if ($iterator == 8) {
                            $earningsTitleEight = $title;
                            $earningsAmountEight = $amount;
                        } else if ($iterator == 9) {
                            $earningsTitleNine = $title;
                            $earningsAmountNine = $amount;
                        } else if ($iterator == 10) {
                            $earningsTitleTen = $title;
                            $earningsAmountTen = $amount;
                        }
                    }
                }


                $iterator = 0;
                $queryEmployeeDeductions = "SELECT title, amount
                FROM salary_deductions_component where salary_id = $salaryId 
                ORDER BY component_number ASC;";
                $resultEmployeeDeductions = mysqli_query($this->con, $queryEmployeeDeductions);
                while ($row = mysqli_fetch_array($resultEmployeeDeductions)) {
                    $title = $row['title'];
                    $amount = $row['amount'];

                    $iterator++;
                    if ($numberOfDeductionsComponents >= $iterator) {
                        if ($iterator == 1) {
                            $deductionsTitleOne = $title;
                            $deductionsAmountOne = $amount;
                        } else if ($iterator == 2) {
                            $deductionsTitleTwo = $title;
                            $deductionsAmountTwo = $amount;
                        } else if ($iterator == 3) {
                            $deductionsTitleThree = $title;
                            $deductionsAmountThree = $amount;
                        } else if ($iterator == 4) {
                            $deductionsTitleFour = $title;
                            $deductionsAmountFour = $amount;
                        } else if ($iterator == 5) {
                            $deductionsTitleFive = $title;
                            $deductionsAmountFive = $amount;
                        } else if ($iterator == 6) {
                            $deductionsTitleSix = $title;
                            $deductionsAmountSix = $amount;
                        } else if ($iterator == 7) {
                            $deductionsTitleSeven = $title;
                            $deductionsAmountSeven = $amount;
                        } else if ($iterator == 8) {
                            $deductionsTitleEight = $title;
                            $deductionsAmountEight = $amount;
                        } else if ($iterator == 9) {
                            $deductionsTitleNine = $title;
                            $deductionsAmountNine = $amount;
                        } else if ($iterator == 10) {
                            $deductionsTitleTen = $title;
                            $deductionsAmountTen = $amount;
                        }
                    }
                }

                $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                    $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                    $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                    $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                    $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                    $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                    $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                    $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                    $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                    $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                    $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                    $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                    0, $schoolId);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsUploadedFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_uploaded FROM salary_month 
            WHERE salary_month_id = ?;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->bind_result($isUploaded);
                $stmt->fetch();
                $stmt->close();
                return $isUploaded;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsReleasedFromSalaryMonthId($salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_released FROM salary_month 
            WHERE salary_month_id = ?;");
            $stmt->bind_param("i", $salaryMonthId);
            if ($stmt->execute()) {
                $stmt->bind_result($isReleased);
                $stmt->fetch();
                $stmt->close();
                return $isReleased;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsUploadedFromSalaryMonthId($isUploaded, $salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary_month SET is_uploaded = ?,date_modified = ? 
            WHERE salary_month.salary_month_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isUploaded, $dateModified, $salaryMonthId);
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

    private function setIsReleasedFromSalaryMonthId($isReleased, $salaryMonthId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary_month SET is_released = ?, date_modified = ?,
            date_salary_released = ? WHERE salary_month.salary_month_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("issi", $isReleased, $dateModified, $dateModified, $salaryMonthId);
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

    private function setSalaryReleasedFromSalaryId($salaryReleased, $salaryId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary SET salary_released = ?, date_modified = ?
            WHERE salary.salary_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $salaryReleased, $dateModified, $salaryId);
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

    private function sendSalaryPackageChangeNotificationToEmployee($employeeId, $schoolTitle, $schoolId, $earningsAmountOne,
                                                                   $earningsAmountTwo, $earningsAmountThree, $earningsAmountFour,
                                                                   $earningsAmountFive, $earningsAmountSix, $earningsAmountSeven,
                                                                   $earningsAmountEight,$earningsAmountNine, $earningsAmountTen,
                                                                   $deductionsAmountOne, $deductionsAmountTwo, $deductionsAmountThree,
                                                                   $deductionsAmountFour,$deductionsAmountFive, $deductionsAmountSix,
                                                                   $deductionsAmountSeven, $deductionsAmountEight,$deductionsAmountNine,
                                                                   $deductionsAmountTen)
    {
        try {
            $user = new user();
            $employees = new employees();
            $salary = new salary();

            $lines = array();

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            $typeId = "salary_package_changes";
            $userIsPrime = true;

            $earnings = $earningsAmountOne + $earningsAmountTwo + $earningsAmountThree + $earningsAmountFour + $earningsAmountFive +
                $earningsAmountSix + $earningsAmountSeven + $earningsAmountEight + $earningsAmountNine + $earningsAmountTen;

            $deductions = $deductionsAmountOne + $deductionsAmountTwo + $deductionsAmountThree + $deductionsAmountFour + $deductionsAmountFive +
                $deductionsAmountSix + $deductionsAmountSeven + $deductionsAmountEight + $deductionsAmountNine + $deductionsAmountTen;

            $totalSalary = $earnings - $deductions + 0;

            setlocale(LC_MONETARY, 'en_IN');

            $totalSalary = money_format('%!i', $totalSalary);
            $earnings = money_format('%!i', $earnings);
            $deductions = money_format('%!i', $deductions);

            $contentTitle = "Salary package has been changed. Total salary now is '".$totalSalary." Rs - Salary package changed";
            $contentText = "";

            $lines[0] = "Title - " . $contentTitle;
            $lines[1] = "Total amount - " . $totalSalary . " Rs";
            $lines[2] = "Earnings - " . $earnings . " Rs";
            $lines[3] = "Deductions - " . $deductions . " Rs";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $salary->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $employeeUserId, $userIsPrime,
                $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendSalaryNotificationToEmployee($salaryId,$employeeId, $numberOfEarningsComponent,
                                                      $numberOfDeductionsComponent, $forTheMonthOf,
                                                      $schoolTitle, $schoolId)
    {
        try {
            $user = new user();
            $employees = new employees();
            $salary = new salary();

            $earningsAmountOne = 0;
            $earningsAmountTwo = 0;
            $earningsAmountThree = 0;
            $earningsAmountFour = 0;
            $earningsAmountFive = 0;
            $earningsAmountSix = 0;
            $earningsAmountSeven = 0;
            $earningsAmountEight = 0;
            $earningsAmountNine = 0;
            $earningsAmountTen = 0;

            $deductionsAmountOne = 0;
            $deductionsAmountTwo = 0;
            $deductionsAmountThree = 0;
            $deductionsAmountFour = 0;
            $deductionsAmountFive = 0;
            $deductionsAmountSix = 0;
            $deductionsAmountSeven = 0;
            $deductionsAmountEight = 0;
            $deductionsAmountNine = 0;
            $deductionsAmountTen = 0;

            $lines = array();

            if ($numberOfEarningsComponent > 0) {
                $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
            }

            if ($numberOfEarningsComponent > 1) {
                $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
            }

            if ($numberOfEarningsComponent > 2) {
                $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
            }

            if ($numberOfEarningsComponent > 3) {
                $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
            }

            if ($numberOfEarningsComponent > 4) {
                $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
            }

            if ($numberOfEarningsComponent > 5) {
                $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
            }

            if ($numberOfEarningsComponent > 6) {
                $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
            }

            if ($numberOfEarningsComponent > 7) {
                $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
            }

            if ($numberOfEarningsComponent > 8) {
                $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
            }

            if ($numberOfEarningsComponent > 9) {
                $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
            }

            if ($numberOfDeductionsComponent > 0) {
                $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
            }

            if ($numberOfDeductionsComponent > 1) {
                $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
            }

            if ($numberOfDeductionsComponent > 2) {
                $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
            }

            if ($numberOfDeductionsComponent > 3) {
                $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
            }

            if ($numberOfDeductionsComponent > 4) {
                $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
            }

            if ($numberOfDeductionsComponent > 5) {
                $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
            }

            if ($numberOfDeductionsComponent > 6) {
                $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
            }

            if ($numberOfDeductionsComponent > 7) {
                $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
            }

            if ($numberOfDeductionsComponent > 8) {
                $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
            }

            if ($numberOfDeductionsComponent > 9) {
                $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
            }

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            $typeId = "salary_released";
            $userIsPrime = true;

            $earnings = $earningsAmountOne + $earningsAmountTwo + $earningsAmountThree + $earningsAmountFour + $earningsAmountFive +
                $earningsAmountSix + $earningsAmountSeven + $earningsAmountEight + $earningsAmountNine + $earningsAmountTen;

            $deductions = $deductionsAmountOne + $deductionsAmountTwo + $deductionsAmountThree + $deductionsAmountFour + $deductionsAmountFive +
                $deductionsAmountSix + $deductionsAmountSeven + $deductionsAmountEight + $deductionsAmountNine + $deductionsAmountTen;

            $totalSalary = $earnings - $deductions + 0;

            setlocale(LC_MONETARY, 'en_IN');

            $totalSalary = money_format('%!i', $totalSalary);
            $earnings = money_format('%!i', $earnings);
            $deductions = money_format('%!i', $deductions);

            $contentTitle = "Salary for the month of " . $forTheMonthOf
                . " has been released. Total salary is ".$totalSalary." Rs - Salary Released";
            $contentText = "";

            $lines[0] = "Title - " . $contentTitle;
            $lines[1] = "Total amount - " . $totalSalary . " Rs";
            $lines[2] = "Earnings - " . $earnings . " Rs";
            $lines[3] = "Deductions - " . $deductions . " Rs";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $salary->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $employeeUserId, $userIsPrime,
                $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

            return true;
        }catch (Exception $e) {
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
            $largeIconAbb = "Sal";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "critical";
            $groupTag = "salary";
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

    private function getEmployeeIdFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM salary 
            WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSalaryMonthIdFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT salary_month_id FROM salary 
            WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($salaryMonthId);
                $stmt->fetch();
                $stmt->close();
                return $salaryMonthId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromSalaryId($isDeleted, $salaryId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE salary SET is_deleted = ?, date_modified = ?
            WHERE salary.salary_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $salaryId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfEmployeeExistsNonDeletedInSalaryMonthlyId($employeeId, $salaryMonthId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT salary_id FROM salary
            WHERE employee_id = ? AND salary_month_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $salaryMonthId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user does not exist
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

    private function checkIfAllSalariesOfMonthAreUploaded($salaryMonthId)
    {
        try {
            $isDeleted = 0;
            $iterator = 0;
            $querySalaryEmployees = "SELECT earnings FROM salary where salary_month_id = $salaryMonthId 
            and is_deleted = $isDeleted and is_template = 0 ORDER BY date_created ASC;";
            $resultSalaryEmployees = mysqli_query($this->con, $querySalaryEmployees);
            while ($row = mysqli_fetch_array($resultSalaryEmployees)) {
                $earnings = $row['earnings'];
                if($earnings > 0){
                    /* Do nothing */
                }else{
                    $iterator++;
                }
            }

            if($iterator > 0){
                return false;
            }else{
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeePackage($employeeId)
    {
        try {
            $salary = new salary();

            $responseListOfEmployeesMonthlySalaries = array();

            $queryListOfEmployeesMonthlySalaries = "select salary_id, employee_id, earnings, deductions, is_template
                number_of_earnings_components, number_of_deductions_components, salary_month_id, salary_released,
                from salary where employee_id = $employeeId and is_deleted = 0 and is_template = 1 
                order by date_created desc limit 1;";
            $resultListOfEmployeesMonthlySalaries = mysqli_query($this->con, $queryListOfEmployeesMonthlySalaries);
            while ($row = mysqli_fetch_array($resultListOfEmployeesMonthlySalaries)) {
                $salaryId = $row['salary_id'];
                $salaryMonthId = $row['salary_month_id'];
                $earnings = $row['earnings'];
                $deductions = $row['deductions'];
                $numberOfEarningsComponent = $row['number_of_earnings_components'];
                $numberOfDeductionsComponent = $row['number_of_deductions_components'];
                $salaryReleased = $row['salary_released'];
                $isTemplate = $row['is_template'];

                $forTheMonthOf = $salary->getForTheMonthOfFromSalaryMonthId($salaryMonthId);
                $dateSalaryReleased = $salary->getDateSalaryReleasedFromSalaryMonthId($salaryMonthId);

                $forTheMonthOfAbb = new DateTime($forTheMonthOf);
                $forTheMonthOfAbb = $forTheMonthOfAbb->format('M');

                $forTheMonthOf = new DateTime($forTheMonthOf);
                $forTheMonthOf = $forTheMonthOf->format('F');

                $dateSalaryReleased = new DateTime($dateSalaryReleased);
                $dateSalaryReleased = $dateSalaryReleased->format('jS F l');

                $earningsTitleOne = "";
                $earningsAmountOne = 0;

                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;

                $earningsTitleThree = "";
                $earningsAmountThree = 0;

                $earningsTitleFour = "";
                $earningsAmountFour = 0;

                $earningsTitleFive = "";
                $earningsAmountFive = 0;

                $earningsTitleSix = "";
                $earningsAmountSix = 0;

                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;

                $earningsTitleEight = "";
                $earningsAmountEight = 0;

                $earningsTitleNine = "";
                $earningsAmountNine = 0;

                $earningsTitleTen = "";
                $earningsAmountTen = 0;

                if ($numberOfEarningsComponent > 0) {
                    $earningsTitleOne = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $earningsAmountOne = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfEarningsComponent > 1) {
                    $earningsTitleTwo = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $earningsAmountTwo = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfEarningsComponent > 2) {
                    $earningsTitleThree = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $earningsAmountThree = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfEarningsComponent > 3) {
                    $earningsTitleFour = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $earningsAmountFour = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfEarningsComponent > 4) {
                    $earningsTitleFive = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $earningsAmountFive = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfEarningsComponent > 5) {
                    $earningsTitleSix = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $earningsAmountSix = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfEarningsComponent > 6) {
                    $earningsTitleSeven = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $earningsAmountSeven = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfEarningsComponent > 7) {
                    $earningsTitleEight = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $earningsAmountEight = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfEarningsComponent > 8) {
                    $earningsTitleNine = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $earningsAmountNine = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfEarningsComponent > 9) {
                    $earningsTitleTen = $salary->getEarningsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $earningsAmountTen = $salary->getEarningsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;

                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;

                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;

                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;

                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;

                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;

                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;

                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;

                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;

                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;

                if ($numberOfDeductionsComponent > 0) {
                    $deductionsTitleOne = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 1);
                    $deductionsAmountOne = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 1);
                }

                if ($numberOfDeductionsComponent > 1) {
                    $deductionsTitleTwo = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 2);
                    $deductionsAmountTwo = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 2);
                }

                if ($numberOfDeductionsComponent > 2) {
                    $deductionsTitleThree = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 3);
                    $deductionsAmountThree = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 3);
                }

                if ($numberOfDeductionsComponent > 3) {
                    $deductionsTitleFour = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 4);
                    $deductionsAmountFour = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 4);
                }

                if ($numberOfDeductionsComponent > 4) {
                    $deductionsTitleFive = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 5);
                    $deductionsAmountFive = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 5);
                }

                if ($numberOfDeductionsComponent > 5) {
                    $deductionsTitleSix = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 6);
                    $deductionsAmountSix = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 6);
                }

                if ($numberOfDeductionsComponent > 6) {
                    $deductionsTitleSeven = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 7);
                    $deductionsAmountSeven = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 7);
                }

                if ($numberOfDeductionsComponent > 7) {
                    $deductionsTitleEight = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 8);
                    $deductionsAmountEight = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 8);
                }

                if ($numberOfDeductionsComponent > 8) {
                    $deductionsTitleNine = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 9);
                    $deductionsAmountNine = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 9);
                }

                if ($numberOfDeductionsComponent > 9) {
                    $deductionsTitleTen = $salary->getDeductionsTitleFromSalaryIdAndComponentNumber($salaryId, 10);
                    $deductionsAmountTen = $salary->getDeductionsAmountFromSalaryIdAndComponentNumber($salaryId, 10);
                }

                $responseListOfEmployeesMonthlySalaries = array(
                    '1' => $salaryId,
                    '2' => $earnings,
                    '3' => $deductions,
                    '4' => $numberOfEarningsComponent,
                    '5' => $numberOfDeductionsComponent,
                    '6' => "",

                    '7' => $forTheMonthOf,
                    '8' => $salaryReleased,
                    '9' => "",
                    'a' => $forTheMonthOfAbb,
                    'b' => $dateSalaryReleased,

                    'c' => $earningsTitleOne,
                    'd' => $earningsAmountOne,

                    'e' => $earningsTitleTwo,
                    'f' => $earningsAmountTwo,

                    'g' => $earningsTitleThree,
                    'h' => $earningsAmountThree,

                    'i' => $earningsTitleFour,
                    'j' => $earningsAmountFour,

                    'k' => $earningsTitleFive,
                    'l' => $earningsAmountFive,

                    'm' => $earningsTitleSix,
                    'n' => $earningsAmountSix,

                    'o' => $earningsTitleSeven,
                    'p' => $earningsAmountSeven,

                    'q' => $earningsTitleEight,
                    'r' => $earningsAmountEight,

                    's' => $earningsTitleNine,
                    't' => $earningsAmountNine,

                    'u' => $earningsTitleTen,
                    'v' => $earningsAmountTen,

                    'w' => $deductionsTitleOne,
                    'x' => $deductionsAmountOne,

                    'y' => $deductionsTitleTwo,
                    'z' => $deductionsAmountTwo,

                    'a1' => $deductionsTitleThree,
                    'a2' => $deductionsAmountThree,

                    'a3' => $deductionsTitleFour,
                    'a4' => $deductionsAmountFour,

                    'a5' => $deductionsTitleFive,
                    'a6' => $deductionsAmountFive,

                    'a7' => $deductionsTitleSix,
                    'a8' => $deductionsAmountSix,

                    'a9' => $deductionsTitleSeven,
                    'b1' => $deductionsAmountSeven,

                    'b2' => $deductionsTitleEight,
                    'b3' => $deductionsAmountEight,

                    'b4' => $deductionsTitleNine,
                    'b5' => $deductionsAmountNine,

                    'b6' => $deductionsTitleTen,
                    'b7' => $deductionsAmountTen,

                    'b8' => $isTemplate
                );
            }

            if (isset($responseListOfEmployeesMonthlySalaries)) {
                return $responseListOfEmployeesMonthlySalaries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function initializeSchoolEmployeeSalaries($schoolId)
    {
        try {
            $salary = new salary();

            $numberOfEarningsComponents = 0;
            $numberOfDeductionsComponents = 0;
            $earningsTitleOne = "";
            $earningsTitleTwo = "";
            $earningsTitleThree = "";
            $earningsTitleFour = "";
            $earningsTitleFive = "";
            $earningsTitleSix = "";
            $earningsTitleSeven = "";
            $earningsTitleEight = "";
            $earningsTitleNine = "";
            $earningsTitleTen = "";

            $deductionsTitleOne = "";
            $deductionsTitleTwo = "";
            $deductionsTitleThree = "";
            $deductionsTitleFour = "";
            $deductionsTitleFive = "";
            $deductionsTitleSix = "";
            $deductionsTitleSeven = "";
            $deductionsTitleEight = "";
            $deductionsTitleNine = "";
            $deductionsTitleTen = "";

            $earningsAmountOne = 0;
            $earningsAmountTwo = 0;
            $earningsAmountThree = 0;
            $earningsAmountFour = 0;
            $earningsAmountFive = 0;
            $earningsAmountSix = 0;
            $earningsAmountSeven = 0;
            $earningsAmountEight = 0;
            $earningsAmountNine = 0;
            $earningsAmountTen = 0;

            $deductionsAmountOne = 0;
            $deductionsAmountTwo = 0;
            $deductionsAmountThree = 0;
            $deductionsAmountFour = 0;
            $deductionsAmountFive = 0;
            $deductionsAmountSix = 0;
            $deductionsAmountSeven = 0;
            $deductionsAmountEight = 0;
            $deductionsAmountNine = 0;
            $deductionsAmountTen = 0;

            $isDeleted = 0;
            $isTemplate = 1;
            $salaryMonthId = null;

            $queryListOfEmployees = "SELECT employee_id FROM employees where is_deleted = $isDeleted and school_id = $schoolId 
                ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];

                $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                    $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                    $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                    $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                    $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                    $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                    $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                    $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                    $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                    $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                    $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                    $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                    $isTemplate, $schoolId);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromSalaryId($salaryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM salary WHERE salary_id = ?;");
            $stmt->bind_param("i", $salaryId);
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

    public function manuallyCreateMonthlySalaryList($salaryMonthId,$schoolId)
    {
        $employees = new employees();
        $salary = new salary();

        $isDeleted = 0;
        $isTemplate = 1;
        //$schoolId = 2;
        //$salaryMonthId = 1;
        $queryListOfEmployees = "SELECT employee_id, salary_id, earnings, deductions, 
                number_of_earnings_components, number_of_deductions_components
                FROM salary where is_deleted = $isDeleted and school_id = $schoolId 
                and is_template = $isTemplate ORDER BY date_created DESC;";
        $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
        while ($row = mysqli_fetch_array($resultListOfEmployees)) {
            $employeeId = $row['employee_id'];
            $employeeIsDeleted = $employees->getIsDeletedFromEmployeeId($employeeId);
            if ($employeeIsDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($salary->checkIfEmployeeSalaryTemplateExists($employeeId)) {
                    $salary->createEmployeeMonthlySalaryThroughTemplate($employeeId, $salaryMonthId, $schoolId);
                } else {

                    echo "\nNo template found employeeId - ".$employeeId;
                    /*$numberOfEarningsComponents = 0;
                    $numberOfDeductionsComponents = 0;
                    $earningsTitleOne = "";
                    $earningsTitleTwo = "";
                    $earningsTitleThree = "";
                    $earningsTitleFour = "";
                    $earningsTitleFive = "";
                    $earningsTitleSix = "";
                    $earningsTitleSeven = "";
                    $earningsTitleEight = "";
                    $earningsTitleNine = "";
                    $earningsTitleTen = "";

                    $deductionsTitleOne = "";
                    $deductionsTitleTwo = "";
                    $deductionsTitleThree = "";
                    $deductionsTitleFour = "";
                    $deductionsTitleFive = "";
                    $deductionsTitleSix = "";
                    $deductionsTitleSeven = "";
                    $deductionsTitleEight = "";
                    $deductionsTitleNine = "";
                    $deductionsTitleTen = "";

                    $earningsAmountOne = 0;
                    $earningsAmountTwo = 0;
                    $earningsAmountThree = 0;
                    $earningsAmountFour = 0;
                    $earningsAmountFive = 0;
                    $earningsAmountSix = 0;
                    $earningsAmountSeven = 0;
                    $earningsAmountEight = 0;
                    $earningsAmountNine = 0;
                    $earningsAmountTen = 0;

                    $deductionsAmountOne = 0;
                    $deductionsAmountTwo = 0;
                    $deductionsAmountThree = 0;
                    $deductionsAmountFour = 0;
                    $deductionsAmountFive = 0;
                    $deductionsAmountSix = 0;
                    $deductionsAmountSeven = 0;
                    $deductionsAmountEight = 0;
                    $deductionsAmountNine = 0;
                    $deductionsAmountTen = 0;

                    $isUploaded = 0;

                    $salary->setIsUploadedFromSalaryMonthId($isUploaded, $salaryMonthId);

                    $salary->createSalary($salaryMonthId, $employeeId, $numberOfEarningsComponents,
                        $numberOfDeductionsComponents, $earningsTitleOne, $earningsAmountOne,
                        $earningsTitleTwo, $earningsAmountTwo, $earningsTitleThree, $earningsAmountThree,
                        $earningsTitleFour, $earningsAmountFour, $earningsTitleFive, $earningsAmountFive,
                        $earningsTitleSix, $earningsAmountSix, $earningsTitleSeven, $earningsAmountSeven,
                        $earningsTitleEight, $earningsAmountEight, $earningsTitleNine, $earningsAmountNine,
                        $earningsTitleTen, $earningsAmountTen, $deductionsTitleOne,
                        $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                        $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                        $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                        $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                        $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                        0, $schoolId);*/
                }
            }
        }
    }

    public function redoEmployeeMonthlySalaryListThroughTemplate($salaryMonthId)
    {
        try {
            $salary = new salary();

            $queryEmployeeSalaryTemplate = "SELECT salary_id, employee_id
            FROM salary where salary_month_id = $salaryMonthId and is_template = 0 and is_deleted = 0 
            ORDER BY date_created DESC;";
            $resultEmployeeSalaryTemplate = mysqli_query($this->con, $queryEmployeeSalaryTemplate);
            while ($row = mysqli_fetch_array($resultEmployeeSalaryTemplate)) {
                $salaryId = $row['salary_id'];
                $employeeId = $row['employee_id'];

                $salary->redoEmployeeSalaryThroughTemplate($salaryId, $employeeId);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function redoEmployeeSalaryThroughTemplate($currentSalaryId, $employeeId)
    {
        try {
            $salary = new salary();
            $schoolId = 2;

            $userPrimeId = 4;
            $userAccountId = 4;
            $userSubAccountType = "SchoolAdmin";

            $queryEmployeeSalaryTemplate = "SELECT salary_id,
            number_of_earnings_components, number_of_deductions_components
            FROM salary where employee_id =  $employeeId and is_template = 1 and is_deleted = 0 
            ORDER BY date_created DESC limit 1;";
            $resultEmployeeSalaryTemplate = mysqli_query($this->con, $queryEmployeeSalaryTemplate);
            while ($row = mysqli_fetch_array($resultEmployeeSalaryTemplate)) {
                $salaryId = $row['salary_id'];
                $numberOfEarningsComponents = $row['number_of_earnings_components'];
                $numberOfDeductionsComponents = $row['number_of_deductions_components'];

                $earningsTitleOne = "";
                $earningsAmountOne = 0;

                $earningsTitleTwo = "";
                $earningsAmountTwo = 0;

                $earningsTitleThree = "";
                $earningsAmountThree = 0;

                $earningsTitleFour = "";
                $earningsAmountFour = 0;

                $earningsTitleFive = "";
                $earningsAmountFive = 0;

                $earningsTitleSix = "";
                $earningsAmountSix = 0;

                $earningsTitleSeven = "";
                $earningsAmountSeven = 0;

                $earningsTitleEight = "";
                $earningsAmountEight = 0;

                $earningsTitleNine = "";
                $earningsAmountNine = 0;

                $earningsTitleTen = "";
                $earningsAmountTen = 0;

                $deductionsTitleOne = "";
                $deductionsAmountOne = 0;

                $deductionsTitleTwo = "";
                $deductionsAmountTwo = 0;

                $deductionsTitleThree = "";
                $deductionsAmountThree = 0;

                $deductionsTitleFour = "";
                $deductionsAmountFour = 0;

                $deductionsTitleFive = "";
                $deductionsAmountFive = 0;

                $deductionsTitleSix = "";
                $deductionsAmountSix = 0;

                $deductionsTitleSeven = "";
                $deductionsAmountSeven = 0;

                $deductionsTitleEight = "";
                $deductionsAmountEight = 0;

                $deductionsTitleNine = "";
                $deductionsAmountNine = 0;

                $deductionsTitleTen = "";
                $deductionsAmountTen = 0;

                $iterator = 0;
                $queryEmployeeEarnings = "SELECT title, amount
                FROM salary_earnings_component where salary_id = $salaryId 
                ORDER BY component_number ASC;";
                $resultEmployeeEarnings = mysqli_query($this->con, $queryEmployeeEarnings);
                while ($row = mysqli_fetch_array($resultEmployeeEarnings)) {
                    $title = $row['title'];
                    $amount = $row['amount'];

                    $iterator++;
                    if ($numberOfEarningsComponents >= $iterator) {
                        if ($iterator == 1) {
                            $earningsTitleOne = $title;
                            $earningsAmountOne = $amount;
                        } else if ($iterator == 2) {
                            $earningsTitleTwo = $title;
                            $earningsAmountTwo = $amount;
                        } else if ($iterator == 3) {
                            $earningsTitleThree = $title;
                            $earningsAmountThree = $amount;
                        } else if ($iterator == 4) {
                            $earningsTitleFour = $title;
                            $earningsAmountFour = $amount;
                        } else if ($iterator == 5) {
                            $earningsTitleFive = $title;
                            $earningsAmountFive = $amount;
                        } else if ($iterator == 6) {
                            $earningsTitleSix = $title;
                            $earningsAmountSix = $amount;
                        } else if ($iterator == 7) {
                            $earningsTitleSeven = $title;
                            $earningsAmountSeven = $amount;
                        } else if ($iterator == 8) {
                            $earningsTitleEight = $title;
                            $earningsAmountEight = $amount;
                        } else if ($iterator == 9) {
                            $earningsTitleNine = $title;
                            $earningsAmountNine = $amount;
                        } else if ($iterator == 10) {
                            $earningsTitleTen = $title;
                            $earningsAmountTen = $amount;
                        }
                    }
                }


                $iterator = 0;
                $queryEmployeeDeductions = "SELECT title, amount
                FROM salary_deductions_component where salary_id = $salaryId 
                ORDER BY component_number ASC;";
                $resultEmployeeDeductions = mysqli_query($this->con, $queryEmployeeDeductions);
                while ($row = mysqli_fetch_array($resultEmployeeDeductions)) {
                    $title = $row['title'];
                    $amount = $row['amount'];

                    $iterator++;
                    if ($numberOfDeductionsComponents >= $iterator) {
                        if ($iterator == 1) {
                            $deductionsTitleOne = $title;
                            $deductionsAmountOne = $amount;
                        } else if ($iterator == 2) {
                            $deductionsTitleTwo = $title;
                            $deductionsAmountTwo = $amount;
                        } else if ($iterator == 3) {
                            $deductionsTitleThree = $title;
                            $deductionsAmountThree = $amount;
                        } else if ($iterator == 4) {
                            $deductionsTitleFour = $title;
                            $deductionsAmountFour = $amount;
                        } else if ($iterator == 5) {
                            $deductionsTitleFive = $title;
                            $deductionsAmountFive = $amount;
                        } else if ($iterator == 6) {
                            $deductionsTitleSix = $title;
                            $deductionsAmountSix = $amount;
                        } else if ($iterator == 7) {
                            $deductionsTitleSeven = $title;
                            $deductionsAmountSeven = $amount;
                        } else if ($iterator == 8) {
                            $deductionsTitleEight = $title;
                            $deductionsAmountEight = $amount;
                        } else if ($iterator == 9) {
                            $deductionsTitleNine = $title;
                            $deductionsAmountNine = $amount;
                        } else if ($iterator == 10) {
                            $deductionsTitleTen = $title;
                            $deductionsAmountTen = $amount;
                        }
                    }
                }

                $salary->updateSalary($currentSalaryId, $numberOfEarningsComponents, $numberOfDeductionsComponents,
                    $earningsTitleOne, $earningsAmountOne, $earningsTitleTwo, $earningsAmountTwo,
                    $earningsTitleThree, $earningsAmountThree, $earningsTitleFour, $earningsAmountFour,
                    $earningsTitleFive, $earningsAmountFive, $earningsTitleSix, $earningsAmountSix,
                    $earningsTitleSeven, $earningsAmountSeven, $earningsTitleEight, $earningsAmountEight,
                    $earningsTitleNine, $earningsAmountNine, $earningsTitleTen, $earningsAmountTen,
                    $deductionsTitleOne, $deductionsAmountOne, $deductionsTitleTwo, $deductionsAmountTwo,
                    $deductionsTitleThree, $deductionsAmountThree, $deductionsTitleFour, $deductionsAmountFour,
                    $deductionsTitleFive, $deductionsAmountFive, $deductionsTitleSix, $deductionsAmountSix,
                    $deductionsTitleSeven, $deductionsAmountSeven, $deductionsTitleEight, $deductionsAmountEight,
                    $deductionsTitleNine, $deductionsAmountNine, $deductionsTitleTen, $deductionsAmountTen,
                    $schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

