package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsLeaderboardObjectModel {
    @SerializedName("leaderboard")
    private final List<ConversationsLeaderboardModel> listOfConversationsLeaderboardModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationsLeaderboardObjectModel(List<ConversationsLeaderboardModel> listOfConversationsLeaderboardModel, String errorMessage, boolean error) {
        this.listOfConversationsLeaderboardModel = listOfConversationsLeaderboardModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ConversationsLeaderboardModel> getListOfConversationsLeaderboardModel() {
        return listOfConversationsLeaderboardModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
