package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class SalaryMonthsModel {
    @SerializedName("1")
    private final int salaryMonthId;
    @SerializedName("2")
    private final String forTheMonthOf;
    @SerializedName("3")
    private final int isUpload;
    @SerializedName("4")
    private final int isReleased;
    @SerializedName("5")
    private final String dateSalaryReleased;
    @SerializedName("6")
    private final String forTheMonthOfAbb;

    @SerializedName("7")
    private final int totalNumberOfEmployees;
    @SerializedName("8")
    private final int totalNumberOfSalaryUploadedEmployees;

    public SalaryMonthsModel(int salaryMonthId, String forTheMonthOf, int isUpload, int isReleased,
                             String dateSalaryReleased, String forTheMonthOfAbb, int totalNumberOfEmployees,
                             int totalNumberOfSalaryUploadedEmployees) {
        this.salaryMonthId = salaryMonthId;
        this.forTheMonthOf = forTheMonthOf;
        this.isUpload = isUpload;
        this.isReleased = isReleased;
        this.dateSalaryReleased = dateSalaryReleased;
        this.forTheMonthOfAbb = forTheMonthOfAbb;
        this.totalNumberOfEmployees = totalNumberOfEmployees;
        this.totalNumberOfSalaryUploadedEmployees = totalNumberOfSalaryUploadedEmployees;
    }

    public int getSalaryMonthId() {
        return salaryMonthId;
    }

    public String getForTheMonthOf() {
        return forTheMonthOf;
    }

    public int getIsUpload() {
        return isUpload;
    }

    public int getIsReleased() {
        return isReleased;
    }

    public String getDateSalaryReleased() {
        return dateSalaryReleased;
    }

    public String getForTheMonthOfAbb() {
        return forTheMonthOfAbb;
    }

    public int getTotalNumberOfEmployees() {
        return totalNumberOfEmployees;
    }

    public int getTotalNumberOfSalaryUploadedEmployees() {
        return totalNumberOfSalaryUploadedEmployees;
    }
}
