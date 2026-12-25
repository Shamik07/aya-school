package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPendingObjectModel {
    @SerializedName("pending_fees")
    private final List<FeesPendingModel> listOfFeesPendingModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesPendingObjectModel(List<FeesPendingModel> listOfFeesPendingModel, String errorMessage, boolean error) {
        this.listOfFeesPendingModel = listOfFeesPendingModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesPendingModel> getListOfFeesPendingModel() {
        return listOfFeesPendingModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
