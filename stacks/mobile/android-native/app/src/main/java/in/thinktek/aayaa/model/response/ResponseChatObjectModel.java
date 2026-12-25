package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseChatObjectModel {
    @SerializedName("response")
    private final ResponseChatModel responseChatModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseChatObjectModel(ResponseChatModel responseChatModel, String errorMessage, boolean error) {
        this.responseChatModel = responseChatModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseChatModel getResponseChatModel() {
        return responseChatModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
