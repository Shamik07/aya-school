package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseSubmitCheckInObjectModel {
    @SerializedName("submit_check_in")
    private final ResponseSubmitCheckInModel responseSubmitCheckInModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseSubmitCheckInObjectModel(ResponseSubmitCheckInModel responseSubmitCheckInModel, String errorMessage, boolean error) {
        this.responseSubmitCheckInModel = responseSubmitCheckInModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseSubmitCheckInModel getResponseSubmitCheckInModel() {
        return responseSubmitCheckInModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
