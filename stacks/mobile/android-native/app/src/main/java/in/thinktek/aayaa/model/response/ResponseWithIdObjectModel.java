package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseWithIdObjectModel {
    @SerializedName("response_id")
    private final int responseId;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseWithIdObjectModel(int responseId, String errorMessage,
                                     boolean error) {
        this.responseId = responseId;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public int getResponseId() {
        return responseId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
