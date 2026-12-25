package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesStudentsObjectModel {
    @SerializedName("fee_students")
    private final List<FeesStudentsModel> listOfFeeStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesStudentsObjectModel(List<FeesStudentsModel> listOfFeeStudentsModel, String errorMessage, boolean error) {
        this.listOfFeeStudentsModel = listOfFeeStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesStudentsModel> getListOfFeeStudentsModel() {
        return listOfFeeStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
