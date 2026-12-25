package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationsOtherPlayersModel {
    @SerializedName("1")
    private final int conversationPlayerId;
    @SerializedName("2")
    private final String userName;

    public ConversationsOtherPlayersModel(int conversationPlayerId, String userName) {
        this.conversationPlayerId = conversationPlayerId;
        this.userName = userName;
    }

    public int getConversationPlayerId() {
        return conversationPlayerId;
    }

    public String getUserName() {
        return userName;
    }
}
