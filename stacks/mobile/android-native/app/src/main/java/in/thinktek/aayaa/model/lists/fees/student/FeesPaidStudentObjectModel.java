package in.thinktek.aayaa.model.lists.fees.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPaidStudentObjectModel {
    @SerializedName("paid_fees")
    private final List<FeesStudentPaidModel> listOfFeesStudentPaidModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesPaidStudentObjectModel(List<FeesStudentPaidModel> listOfFeesStudentPaidModel,
                                      String errorMessage, boolean error) {
        this.listOfFeesStudentPaidModel = listOfFeesStudentPaidModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesStudentPaidModel> getListOfFeesStudentPaidModel() {
        return listOfFeesStudentPaidModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
