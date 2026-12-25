package in.thinktek.aayaa.model.lists.guest.guestSchool.coursesAndFees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesAndFeesPlanModel {
    @SerializedName("1")
    private final int coursesOfferedPrimeSchoolFeePlanId;
    @SerializedName("2")
    public String courseTitle;
    @SerializedName("3")
    public String totalPostTax;
    @SerializedName("4")
    public int isPlan;
    @SerializedName("5")
    private final String lastUpdated;

    @SerializedName("6")
    public String planTitle;
    @SerializedName("7")
    public String planDescription;
    @SerializedName("8")
    public int hasInstallments;
    @SerializedName("9")
    public String numberOfInstallments;
    @SerializedName("a")
    private final String numberOfDaysBetweenInstallments;
    @SerializedName("b")
    public String totalPreTaxCost;
    @SerializedName("c")
    public String taxRate;
    @SerializedName("d")
    public String taxTitle;
    @SerializedName("e")
    public String taxCost;
    @SerializedName("f")
    private final String courseYearTitle;

    public GuestSchoolCoursesAndFeesPlanModel(int coursesOfferedPrimeSchoolFeePlanId, String courseTitle, String totalPostTax,
                                              int isPlan, String lastUpdated, String planTitle, String planDescription,
                                              int hasInstallments, String numberOfInstallments,
                                              String numberOfDaysBetweenInstallments, String totalPreTaxCost,
                                              String taxRate, String taxTitle, String taxCost,
                                              String courseYearTitle) {
        this.coursesOfferedPrimeSchoolFeePlanId = coursesOfferedPrimeSchoolFeePlanId;
        this.courseTitle = courseTitle;
        this.totalPostTax = totalPostTax;
        this.isPlan = isPlan;
        this.lastUpdated = lastUpdated;
        this.planTitle = planTitle;
        this.planDescription = planDescription;
        this.hasInstallments = hasInstallments;
        this.numberOfInstallments = numberOfInstallments;
        this.numberOfDaysBetweenInstallments = numberOfDaysBetweenInstallments;
        this.totalPreTaxCost = totalPreTaxCost;
        this.taxRate = taxRate;
        this.taxTitle = taxTitle;
        this.taxCost = taxCost;
        this.courseYearTitle = courseYearTitle;
    }

    public int getCoursesOfferedPrimeSchoolFeePlanId() {
        return coursesOfferedPrimeSchoolFeePlanId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public int getIsPlan() {
        return isPlan;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public String getPlanDescription() {
        return planDescription;
    }

    public int getHasInstallments() {
        return hasInstallments;
    }

    public String getNumberOfInstallments() {
        return numberOfInstallments;
    }

    public String getNumberOfDaysBetweenInstallments() {
        return numberOfDaysBetweenInstallments;
    }

    public String getTotalPreTaxCost() {
        return totalPreTaxCost;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public String getTaxCost() {
        return taxCost;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }
}
