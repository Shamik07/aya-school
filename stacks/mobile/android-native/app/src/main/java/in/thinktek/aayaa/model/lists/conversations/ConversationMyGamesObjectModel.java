package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationMyGamesObjectModel {
    @SerializedName("games")
    private final List<ConversationMyGamesModel> listOfConversationMyGamesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationMyGamesObjectModel(List<ConversationMyGamesModel> listOfConversationMyGamesModel, String errorMessage, boolean error) {
        this.listOfConversationMyGamesModel = listOfConversationMyGamesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ConversationMyGamesModel> getListOfConversationMyGamesModel() {
        return listOfConversationMyGamesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
