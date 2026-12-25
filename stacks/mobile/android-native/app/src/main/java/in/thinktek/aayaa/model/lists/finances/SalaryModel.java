package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class SalaryModel {
    @SerializedName("1")
    private final int salaryId;
    @SerializedName("2")
    private final double earnings;
    @SerializedName("3")
    private final double deductions;
    
    @SerializedName("4")
    private final int numberOfEarningsComponent;
    @SerializedName("5")
    private final int numberOfDeductionsComponent;
    @SerializedName("6")
    private final String userSubAccountType;

    @SerializedName("7")
    private final String userName;
    @SerializedName("8")
    private final int userHasImage;
    @SerializedName("9")
    private final String userImageLink;
    @SerializedName("a")
    private final String userAbb;
    @SerializedName("b")
    private final String jobTitle;

    @SerializedName("c")
    private final String earningsTitleOne;
    @SerializedName("d")
    private final double earningsAmountOne;

    @SerializedName("e")
    private final String earningsTitleTwo;
    @SerializedName("f")
    private final double earningsAmountTwo;

    @SerializedName("g")
    private final String earningsTitleThree;
    @SerializedName("h")
    private final double earningsAmountThree;

    @SerializedName("i")
    private final String earningsTitleFour;
    @SerializedName("j")
    private final double earningsAmountFour;

    @SerializedName("k")
    private final String earningsTitleFive;
    @SerializedName("l")
    private final double earningsAmountFive;

    @SerializedName("m")
    private final String earningsTitleSix;
    @SerializedName("n")
    private final double earningsAmountSix;

    @SerializedName("o")
    private final String earningsTitleSeven;
    @SerializedName("p")
    private final double earningsAmountSeven;

    @SerializedName("q")
    private final String earningsTitleEight;
    @SerializedName("r")
    private final double earningsAmountEight;

    @SerializedName("s")
    private final String earningsTitleNine;
    @SerializedName("t")
    private final double earningsAmountNine;

    @SerializedName("u")
    private final String earningsTitleTen;
    @SerializedName("v")
    private final double earningsAmountTen;

    @SerializedName("w")
    private final String deductionsTitleOne;
    @SerializedName("x")
    private final double deductionsAmountOne;

    @SerializedName("y")
    private final String deductionsTitleTwo;
    @SerializedName("z")
    private final double deductionsAmountTwo;

    @SerializedName("a1")
    private final String deductionsTitleThree;
    @SerializedName("a2")
    private final double deductionsAmountThree;

    @SerializedName("a3")
    private final String deductionsTitleFour;
    @SerializedName("a4")
    private final double deductionsAmountFour;

    @SerializedName("a5")
    private final String deductionsTitleFive;
    @SerializedName("a6")
    private final double deductionsAmountFive;

    @SerializedName("a7")
    private final String deductionsTitleSix;
    @SerializedName("a8")
    private final double deductionsAmountSix;

    @SerializedName("a9")
    private final String deductionsTitleSeven;
    @SerializedName("b1")
    private final double deductionsAmountSeven;

    @SerializedName("b2")
    private final String deductionsTitleEight;
    @SerializedName("b3")
    private final double deductionsAmountEight;

    @SerializedName("b4")
    private final String deductionsTitleNine;
    @SerializedName("b5")
    private final double deductionsAmountNine;

    @SerializedName("b6")
    private final String deductionsTitleTen;
    @SerializedName("b7")
    private final double deductionsAmountTen;
    @SerializedName("b8")
    private final int isTemplate;


    public SalaryModel(int salaryId, double earnings, double deductions, int numberOfEarningsComponent,
                       int numberOfDeductionsComponent, String userSubAccountType, String userName,
                       int userHasImage, String userImageLink, String userAbb,
                       String jobTitle, String earningsTitleOne, double earningsAmountOne,
                       String earningsTitleTwo, double earningsAmountTwo, String earningsTitleThree,
                       double earningsAmountThree, String earningsTitleFour, double earningsAmountFour,
                       String earningsTitleFive, double earningsAmountFive, String earningsTitleSix,
                       double earningsAmountSix, String earningsTitleSeven, double earningsAmountSeven,
                       String earningsTitleEight, double earningsAmountEight, String earningsTitleNine,
                       double earningsAmountNine, String earningsTitleTen, double earningsAmountTen,
                       String deductionsTitleOne, double deductionsAmountOne, String deductionsTitleTwo,
                       double deductionsAmountTwo, String deductionsTitleThree, double deductionsAmountThree,
                       String deductionsTitleFour, double deductionsAmountFour, String deductionsTitleFive,
                       double deductionsAmountFive, String deductionsTitleSix, double deductionsAmountSix,
                       String deductionsTitleSeven, double deductionsAmountSeven, String deductionsTitleEight,
                       double deductionsAmountEight, String deductionsTitleNine, double deductionsAmountNine,
                       String deductionsTitleTen, double deductionsAmountTen, int isTemplate) {

        this.salaryId = salaryId;
        this.earnings = earnings;
        this.deductions = deductions;
        this.numberOfEarningsComponent = numberOfEarningsComponent;
        this.numberOfDeductionsComponent = numberOfDeductionsComponent;
        this.userSubAccountType = userSubAccountType;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.jobTitle = jobTitle;
        this.earningsTitleOne = earningsTitleOne;
        this.earningsAmountOne = earningsAmountOne;
        this.earningsTitleTwo = earningsTitleTwo;
        this.earningsAmountTwo = earningsAmountTwo;
        this.earningsTitleThree = earningsTitleThree;
        this.earningsAmountThree = earningsAmountThree;
        this.earningsTitleFour = earningsTitleFour;
        this.earningsAmountFour = earningsAmountFour;
        this.earningsTitleFive = earningsTitleFive;
        this.earningsAmountFive = earningsAmountFive;
        this.earningsTitleSix = earningsTitleSix;
        this.earningsAmountSix = earningsAmountSix;
        this.earningsTitleSeven = earningsTitleSeven;
        this.earningsAmountSeven = earningsAmountSeven;
        this.earningsTitleEight = earningsTitleEight;
        this.earningsAmountEight = earningsAmountEight;
        this.earningsTitleNine = earningsTitleNine;
        this.earningsAmountNine = earningsAmountNine;
        this.earningsTitleTen = earningsTitleTen;
        this.earningsAmountTen = earningsAmountTen;
        this.deductionsTitleOne = deductionsTitleOne;
        this.deductionsAmountOne = deductionsAmountOne;
        this.deductionsTitleTwo = deductionsTitleTwo;
        this.deductionsAmountTwo = deductionsAmountTwo;
        this.deductionsTitleThree = deductionsTitleThree;
        this.deductionsAmountThree = deductionsAmountThree;
        this.deductionsTitleFour = deductionsTitleFour;
        this.deductionsAmountFour = deductionsAmountFour;
        this.deductionsTitleFive = deductionsTitleFive;
        this.deductionsAmountFive = deductionsAmountFive;
        this.deductionsTitleSix = deductionsTitleSix;
        this.deductionsAmountSix = deductionsAmountSix;
        this.deductionsTitleSeven = deductionsTitleSeven;
        this.deductionsAmountSeven = deductionsAmountSeven;
        this.deductionsTitleEight = deductionsTitleEight;
        this.deductionsAmountEight = deductionsAmountEight;
        this.deductionsTitleNine = deductionsTitleNine;
        this.deductionsAmountNine = deductionsAmountNine;
        this.deductionsTitleTen = deductionsTitleTen;
        this.deductionsAmountTen = deductionsAmountTen;
        this.isTemplate = isTemplate;
    }

    public int getSalaryId() {
        return salaryId;
    }

    public double getEarnings() {
        return earnings;
    }

    public double getDeductions() {
        return deductions;
    }

    public int getNumberOfEarningsComponent() {
        return numberOfEarningsComponent;
    }

    public int getNumberOfDeductionsComponent() {
        return numberOfDeductionsComponent;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getEarningsTitleOne() {
        return earningsTitleOne;
    }

    public double getEarningsAmountOne() {
        return earningsAmountOne;
    }

    public String getEarningsTitleTwo() {
        return earningsTitleTwo;
    }

    public double getEarningsAmountTwo() {
        return earningsAmountTwo;
    }

    public String getEarningsTitleThree() {
        return earningsTitleThree;
    }

    public double getEarningsAmountThree() {
        return earningsAmountThree;
    }

    public String getEarningsTitleFour() {
        return earningsTitleFour;
    }

    public double getEarningsAmountFour() {
        return earningsAmountFour;
    }

    public String getEarningsTitleFive() {
        return earningsTitleFive;
    }

    public double getEarningsAmountFive() {
        return earningsAmountFive;
    }

    public String getEarningsTitleSix() {
        return earningsTitleSix;
    }

    public double getEarningsAmountSix() {
        return earningsAmountSix;
    }

    public String getEarningsTitleSeven() {
        return earningsTitleSeven;
    }

    public double getEarningsAmountSeven() {
        return earningsAmountSeven;
    }

    public String getEarningsTitleEight() {
        return earningsTitleEight;
    }

    public double getEarningsAmountEight() {
        return earningsAmountEight;
    }

    public String getEarningsTitleNine() {
        return earningsTitleNine;
    }

    public double getEarningsAmountNine() {
        return earningsAmountNine;
    }

    public String getEarningsTitleTen() {
        return earningsTitleTen;
    }

    public double getEarningsAmountTen() {
        return earningsAmountTen;
    }

    public String getDeductionsTitleOne() {
        return deductionsTitleOne;
    }

    public double getDeductionsAmountOne() {
        return deductionsAmountOne;
    }

    public String getDeductionsTitleTwo() {
        return deductionsTitleTwo;
    }

    public double getDeductionsAmountTwo() {
        return deductionsAmountTwo;
    }

    public String getDeductionsTitleThree() {
        return deductionsTitleThree;
    }

    public double getDeductionsAmountThree() {
        return deductionsAmountThree;
    }

    public String getDeductionsTitleFour() {
        return deductionsTitleFour;
    }

    public double getDeductionsAmountFour() {
        return deductionsAmountFour;
    }

    public String getDeductionsTitleFive() {
        return deductionsTitleFive;
    }

    public double getDeductionsAmountFive() {
        return deductionsAmountFive;
    }

    public String getDeductionsTitleSix() {
        return deductionsTitleSix;
    }

    public double getDeductionsAmountSix() {
        return deductionsAmountSix;
    }

    public String getDeductionsTitleSeven() {
        return deductionsTitleSeven;
    }

    public double getDeductionsAmountSeven() {
        return deductionsAmountSeven;
    }

    public String getDeductionsTitleEight() {
        return deductionsTitleEight;
    }

    public double getDeductionsAmountEight() {
        return deductionsAmountEight;
    }

    public String getDeductionsTitleNine() {
        return deductionsTitleNine;
    }

    public double getDeductionsAmountNine() {
        return deductionsAmountNine;
    }

    public String getDeductionsTitleTen() {
        return deductionsTitleTen;
    }

    public double getDeductionsAmountTen() {
        return deductionsAmountTen;
    }

    public int getIsTemplate() {
        return isTemplate;
    }
}
