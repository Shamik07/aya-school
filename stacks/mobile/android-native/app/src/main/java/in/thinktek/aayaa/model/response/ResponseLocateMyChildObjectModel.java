package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseLocateMyChildObjectModel {
    @SerializedName("student_location")
    private final ResponseLocateMyChildModel responseLocateMyChildModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseLocateMyChildObjectModel(ResponseLocateMyChildModel responseLocateMyChildModel, String errorMessage, boolean error) {
        this.responseLocateMyChildModel = responseLocateMyChildModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseLocateMyChildModel getResponseLocateMyChildModel() {
        return responseLocateMyChildModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
