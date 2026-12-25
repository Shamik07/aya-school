package in.thinktek.aayaa.model.lists.social.chat.chatUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatUsersListModel {
    @SerializedName("1")
    private final int chatUserId;
    @SerializedName("2")
    private final int isCreator;
    @SerializedName("3")
    private final int isAdmin;
    @SerializedName("5")
    private final String userName;
    @SerializedName("6")
    private final String userStatus;
    @SerializedName("7")
    private final int userHasProfilePic;
    @SerializedName("8")
    private final String userProfilePic;
    @SerializedName("9")
    private final String userAbb;
    @SerializedName("a")
    private final int isUserOnline;
    @SerializedName("b")
    private final String lastSeen;
    @SerializedName("c")
    private final String joinedAgo;
    @SerializedName("d")
    private final int chatUserPrimeId;
    @SerializedName("e")
    private final int chatUserAccountId;
    @SerializedName("f")
    private final String chatUserSubAccountType;

    public ChatUsersListModel(int chatUserId, int isCreator, int isAdmin,
                              String userName, String userStatus, int userHasProfilePic,
                              String userProfilePic, String userAbb,
                              int isUserOnline, String lastSeen,
                              String joinedAgo, int chatUserPrimeId,
                              int chatUserAccountId, String chatUserSubAccountType) {
        this.chatUserId = chatUserId;
        this.isCreator = isCreator;
        this.isAdmin = isAdmin;
        this.userName = userName;
        this.userStatus = userStatus;
        this.userHasProfilePic = userHasProfilePic;
        this.userProfilePic = userProfilePic;
        this.userAbb = userAbb;
        this.isUserOnline = isUserOnline;
        this.lastSeen = lastSeen;
        this.joinedAgo = joinedAgo;
        this.chatUserPrimeId = chatUserPrimeId;
        this.chatUserAccountId = chatUserAccountId;
        this.chatUserSubAccountType = chatUserSubAccountType;
    }

    public int getChatUserId() {
        return chatUserId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserStatus() {
        return userStatus;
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

    public int getIsUserOnline() {
        return isUserOnline;
    }

    public String getLastSeen() {
        return lastSeen;
    }

    public String getJoinedAgo() {
        return joinedAgo;
    }

    public int getChatUserPrimeId() {
        return chatUserPrimeId;
    }

    public int getChatUserAccountId() {
        return chatUserAccountId;
    }

    public String getChatUserSubAccountType() {
        return chatUserSubAccountType;
    }
}
