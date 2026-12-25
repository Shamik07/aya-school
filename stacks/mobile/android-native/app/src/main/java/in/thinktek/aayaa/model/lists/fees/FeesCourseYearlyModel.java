package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesCourseYearlyModel {
    @SerializedName("1")
    private final int primeSchoolFeePlanId;
    @SerializedName("2")
    private final int isPublic;
    @SerializedName("3")
    private final String planTitle;
    @SerializedName("4")
    private final String planDescription;
    @SerializedName("5")
    private final int hasInstallments;
    @SerializedName("6")
    private final String numberOfDaysBetweenInstallments;
    @SerializedName("7")
    private final int numberOfInstallments;
    @SerializedName("8")
    private final String totalPreTaxCost;
    @SerializedName("9")
    private final String taxRate;
    @SerializedName("a")
    private final String taxTitle;
    @SerializedName("b")
    private final String taxCost;
    @SerializedName("c")
    private final String totalPostTax;
    @SerializedName("d")
    private final String dateCreated;
    @SerializedName("e")
    private final int iterator;
    @SerializedName("f")
    private final String numberOfStudents;
    @SerializedName("g")
    private final String numberOfPaidStudents;

    public FeesCourseYearlyModel(int primeSchoolFeePlanId, int isPublic, String planTitle,
                                 String planDescription, int hasInstallments,
                                 String numberOfDaysBetweenInstallments, int numberOfInstallments,
                                 String totalPreTaxCost, String taxRate, String taxTitle,
                                 String taxCost, String totalPostTax, String dateCreated,
                                 int iterator, String numberOfStudents,
                                 String numberOfPaidStudents) {
        this.primeSchoolFeePlanId = primeSchoolFeePlanId;
        this.isPublic = isPublic;
        this.planTitle = planTitle;
        this.planDescription = planDescription;
        this.hasInstallments = hasInstallments;
        this.numberOfDaysBetweenInstallments = numberOfDaysBetweenInstallments;
        this.numberOfInstallments = numberOfInstallments;
        this.totalPreTaxCost = totalPreTaxCost;
        this.taxRate = taxRate;
        this.taxTitle = taxTitle;
        this.taxCost = taxCost;
        this.totalPostTax = totalPostTax;
        this.dateCreated = dateCreated;
        this.iterator = iterator;
        this.numberOfStudents = numberOfStudents;
        this.numberOfPaidStudents = numberOfPaidStudents;
    }

    public int getPrimeSchoolFeePlanId() {
        return primeSchoolFeePlanId;
    }

    public int getIsPublic() {
        return isPublic;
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

    public String getNumberOfDaysBetweenInstallments() {
        return numberOfDaysBetweenInstallments;
    }

    public int getNumberOfInstallments() {
        return numberOfInstallments;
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

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIterator() {
        return iterator;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getNumberOfPaidStudents() {
        return numberOfPaidStudents;
    }
}