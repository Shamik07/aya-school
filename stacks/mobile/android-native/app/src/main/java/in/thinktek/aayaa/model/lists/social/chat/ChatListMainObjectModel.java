package in.thinktek.aayaa.model.lists.social.chat;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatListMainObjectModel {
    @SerializedName("chats")
    private final ChatListObjectModel chatListObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ChatListMainObjectModel(ChatListObjectModel chatListObjectModel, String errorMessage, boolean error) {
        this.chatListObjectModel = chatListObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ChatListObjectModel getChatListObjectModel() {
        return chatListObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
