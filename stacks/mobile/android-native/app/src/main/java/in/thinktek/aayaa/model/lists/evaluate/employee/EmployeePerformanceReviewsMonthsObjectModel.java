package in.thinktek.aayaa.model.lists.evaluate.employee;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeePerformanceReviewsMonthsObjectModel {

    @SerializedName("reviews")
    private final List<EmployeePerformanceReviewsMonthsModel> listOfEmployeePerformanceReviewsMonthsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EmployeePerformanceReviewsMonthsObjectModel(List<EmployeePerformanceReviewsMonthsModel> listOfEmployeePerformanceReviewsMonthsModel, String errorMessage, boolean error) {
        this.listOfEmployeePerformanceReviewsMonthsModel = listOfEmployeePerformanceReviewsMonthsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EmployeePerformanceReviewsMonthsModel> getListOfEmployeePerformanceReviewsMonthsModel() {
        return listOfEmployeePerformanceReviewsMonthsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
