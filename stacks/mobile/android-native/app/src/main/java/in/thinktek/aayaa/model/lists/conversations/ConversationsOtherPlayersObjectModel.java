package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsOtherPlayersObjectModel {
    @SerializedName("players")
    private final List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationsOtherPlayersObjectModel(List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel, String errorMessage, boolean error) {
        this.listOfConversationsOtherPlayersModel = listOfConversationsOtherPlayersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ConversationsOtherPlayersModel> getListOfConversationsOtherPlayersModel() {
        return listOfConversationsOtherPlayersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
