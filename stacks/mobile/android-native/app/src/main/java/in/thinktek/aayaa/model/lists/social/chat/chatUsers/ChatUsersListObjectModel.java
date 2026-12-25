package in.thinktek.aayaa.model.lists.social.chat.chatUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatUsersListObjectModel {
    @SerializedName("chat_users")
    private final List<ChatUsersListModel> listOfChatUsersListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ChatUsersListObjectModel(List<ChatUsersListModel> listOfChatUsersListModel,
                                    String errorMessage, boolean error) {
        this.listOfChatUsersListModel = listOfChatUsersListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ChatUsersListModel> getListOfChatUsersListModel() {
        return listOfChatUsersListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
