package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseCreateUpdateJobProfileObjectModel {
    @SerializedName("create_update_job_profile")
    private final ResponseCreateUpdateJobProfileModel responseCreateUpdateJobProfileModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseCreateUpdateJobProfileObjectModel(ResponseCreateUpdateJobProfileModel responseCreateUpdateJobProfileModel,
                                                     String errorMessage, boolean error) {
        this.responseCreateUpdateJobProfileModel = responseCreateUpdateJobProfileModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseCreateUpdateJobProfileModel getResponseCreateUpdateJobProfileModel() {
        return responseCreateUpdateJobProfileModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
