package in.thinktek.aayaa.model.lists.fees.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPendingStudentObjectModel {
    @SerializedName("pending_fees")
    private final List<FeesPendingStudentModel> listOfFeesPendingStudentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesPendingStudentObjectModel(List<FeesPendingStudentModel> listOfFeesPendingStudentModel, String errorMessage, boolean error) {
        this.listOfFeesPendingStudentModel = listOfFeesPendingStudentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesPendingStudentModel> getListOfFeesPendingStudentModel() {
        return listOfFeesPendingStudentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
