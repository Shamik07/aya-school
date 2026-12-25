package in.thinktek.aayaa.model.lists.evaluate.employee;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeePerformanceReviewsObjectModel {

    @SerializedName("reviews")
    private final List<EmployeePerformanceReviewsModel> listOfEmployeePerformanceReviewsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EmployeePerformanceReviewsObjectModel(List<EmployeePerformanceReviewsModel> listOfEmployeePerformanceReviewsModel, String errorMessage, boolean error) {
        this.listOfEmployeePerformanceReviewsModel = listOfEmployeePerformanceReviewsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EmployeePerformanceReviewsModel> getListOfEmployeePerformanceReviewsModel() {
        return listOfEmployeePerformanceReviewsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
