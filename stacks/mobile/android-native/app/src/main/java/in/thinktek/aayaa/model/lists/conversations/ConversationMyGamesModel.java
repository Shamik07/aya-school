package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationMyGamesModel {
    @SerializedName("1")
    private final int conversationGameId;
    @SerializedName("2")
    private final int isCreator;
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
    private final String dateCreated;
    @SerializedName("b")
    private final int isClosed;
    @SerializedName("c")
    private final int points;
    @SerializedName("d")
    private final String title;
    @SerializedName("e")
    private final int isLeader;
    @SerializedName("f")
    private final int leaderPoints;
    @SerializedName("g")
    private final String leaderUserName;

    public ConversationMyGamesModel(int conversationGameId, int isCreator, String userName,
                                    int userHasProfilePic, String userProfilePic, String userAbb,
                                    int userPrimeId, int userAccountId, String userSubAccountType,
                                    String dateCreated, int isClosed, int points, String title,
                                    int isLeader, int leaderPoints, String leaderUserName) {
        this.conversationGameId = conversationGameId;
        this.isCreator = isCreator;
        this.userName = userName;
        this.userHasProfilePic = userHasProfilePic;
        this.userProfilePic = userProfilePic;
        this.userAbb = userAbb;
        this.userPrimeId = userPrimeId;
        this.userAccountId = userAccountId;
        this.userSubAccountType = userSubAccountType;
        this.dateCreated = dateCreated;
        this.isClosed = isClosed;
        this.points = points;
        this.title = title;
        this.isLeader = isLeader;
        this.leaderPoints = leaderPoints;
        this.leaderUserName = leaderUserName;
    }

    public int getConversationGameId() {
        return conversationGameId;
    }

    public int getIsCreator() {
        return isCreator;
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

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public int getPoints() {
        return points;
    }

    public String getTitle() {
        return title;
    }

    public int getIsLeader() {
        return isLeader;
    }

    public int getLeaderPoints() {
        return leaderPoints;
    }

    public String getLeaderUserName() {
        return leaderUserName;
    }
}
