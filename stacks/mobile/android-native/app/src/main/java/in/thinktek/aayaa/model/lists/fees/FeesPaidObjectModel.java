package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPaidObjectModel {
    @SerializedName("paid_fees")
    private final List<FeesPaidModel> listOfFeesPaidModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesPaidObjectModel(List<FeesPaidModel> listOfFeesPaidModel, String errorMessage, boolean error) {
        this.listOfFeesPaidModel = listOfFeesPaidModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesPaidModel> getListOfFeesPaidModel() {
        return listOfFeesPaidModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
