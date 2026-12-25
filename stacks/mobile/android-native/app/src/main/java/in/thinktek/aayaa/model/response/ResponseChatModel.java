package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseChatModel {
    @SerializedName("error")
    private final boolean error;
    @SerializedName("error_message")
    private final String errorMessage;

    @SerializedName("chat_id")
    private final int chatId;
    @SerializedName("chat_user_id")
    private final int chatUserId;
    @SerializedName("chat_is_active")
    private final int chatIsActive;

    public ResponseChatModel(boolean error, String errorMessage, int chatId,
                             int chatUserId, int chatIsActive) {
        this.error = error;
        this.errorMessage = errorMessage;
        this.chatId = chatId;
        this.chatUserId = chatUserId;
        this.chatIsActive = chatIsActive;
    }

    public boolean isError() {
        return error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getChatId() {
        return chatId;
    }

    public int getChatUserId() {
        return chatUserId;
    }

    public int getChatIsActive() {
        return chatIsActive;
    }
}
