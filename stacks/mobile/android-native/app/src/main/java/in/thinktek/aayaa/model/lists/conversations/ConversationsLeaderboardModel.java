package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationsLeaderboardModel {
    @SerializedName("1")
    private final int conversationPlayerId;
    @SerializedName("2")
    private final String points;
    @SerializedName("3")
    private final String userName;
    @SerializedName("4")
    private final int userHasProfilePic;
    @SerializedName("5")
    private final String userProfilePic;
    @SerializedName("6")
    private final String userAbb;
    @SerializedName("7")
    private final int userPrimeId;
    @SerializedName("8")
    private final int userAccountId;
    @SerializedName("9")
    private final String userSubAccountType;
    @SerializedName("a")
    private final int currentPlayerIsCreator;

    public ConversationsLeaderboardModel(int conversationPlayerId, String points, String userName,
                                         int userHasProfilePic, String userProfilePic, String userAbb,
                                         int userPrimeId, int userAccountId, String userSubAccountType,
                                         int currentPlayerIsCreator) {
        this.conversationPlayerId = conversationPlayerId;
        this.points = points;
        this.userName = userName;
        this.userHasProfilePic = userHasProfilePic;
        this.userProfilePic = userProfilePic;
        this.userAbb = userAbb;
        this.userPrimeId = userPrimeId;
        this.userAccountId = userAccountId;
        this.userSubAccountType = userSubAccountType;
        this.currentPlayerIsCreator = currentPlayerIsCreator;
    }

    public int getConversationPlayerId() {
        return conversationPlayerId;
    }

    public String getPoints() {
        return points;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasProfilePic() {
        return userHasProfilePic;
    }

    public String getUserProfilePic() {
        return userProfilePic;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getUserAccountId() {
        return userAccountId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getCurrentPlayerIsCreator() {
        return currentPlayerIsCreator;
    }
}
