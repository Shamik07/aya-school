package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualContactModel {
    @SerializedName("1")
    private final int contactId;
    @SerializedName("2")
    private final int isConnected;
    @SerializedName("3")
    private final int hasConnectionRequest;
    @SerializedName("4")
    private final int connectionIsPending;
    @SerializedName("5")
    private final int hasChat;
    @SerializedName("6")
    private final int chatId;

    @SerializedName("7")
    private final String chatRoom;
    @SerializedName("8")
    private final int contactUserPrimeId;
    @SerializedName("9")
    private final int contactUserAccountId;
    @SerializedName("a")
    private final String contactUserSubAccountType;
    @SerializedName("b")
    private final String contactUserName;
    @SerializedName("c")
    private final String contactUserEmail;
    @SerializedName("d")
    private final String contactUserStatus;

    @SerializedName("e")
    private final String contactUserAbb;
    @SerializedName("f")
    private final int contactUserHasProfilePic;

    @SerializedName("g")
    private final String contactUserProfilePicLink;
    @SerializedName("h")
    private final String contactUserRectanglePicLink;
    @SerializedName("i")
    private final int contactUserOnline;
    @SerializedName("j")
    private final String contactUserLastSeen;
    @SerializedName("k")
    private final int currentUserHasBlocked;
    @SerializedName("l")
    private final int currentUserHasBeenBlocked;

    @SerializedName("m")
    private final int connectionRequestId;

    public IndividualContactModel(int contactId, int isConnected, int hasConnectionRequest,
                                  int connectionIsPending, int hasChat, int chatId,
                                  String chatRoom, int contactUserPrimeId, int contactUserAccountId,
                                  String contactUserSubAccountType, String contactUserName,
                                  String contactUserEmail, String contactUserStatus, String contactUserAbb,
                                  int contactUserHasProfilePic, String contactUserProfilePicLink,
                                  String contactUserRectanglePicLink, int contactUserOnline,
                                  String contactUserLastSeen, int currentUserHasBlocked,
                                  int currentUserHasBeenBlocked, int connectionRequestId) {
        this.contactId = contactId;
        this.isConnected = isConnected;
        this.hasConnectionRequest = hasConnectionRequest;
        this.connectionIsPending = connectionIsPending;
        this.hasChat = hasChat;
        this.chatId = chatId;
        this.chatRoom = chatRoom;
        this.contactUserPrimeId = contactUserPrimeId;
        this.contactUserAccountId = contactUserAccountId;
        this.contactUserSubAccountType = contactUserSubAccountType;
        this.contactUserName = contactUserName;
        this.contactUserEmail = contactUserEmail;
        this.contactUserStatus = contactUserStatus;
        this.contactUserAbb = contactUserAbb;
        this.contactUserHasProfilePic = contactUserHasProfilePic;
        this.contactUserProfilePicLink = contactUserProfilePicLink;
        this.contactUserRectanglePicLink = contactUserRectanglePicLink;
        this.contactUserOnline = contactUserOnline;
        this.contactUserLastSeen = contactUserLastSeen;
        this.currentUserHasBlocked = currentUserHasBlocked;
        this.currentUserHasBeenBlocked = currentUserHasBeenBlocked;
        this.connectionRequestId = connectionRequestId;
    }

    public int getContactId() {
        return contactId;
    }

    public int getIsConnected() {
        return isConnected;
    }

    public int getHasConnectionRequest() {
        return hasConnectionRequest;
    }

    public int getConnectionIsPending() {
        return connectionIsPending;
    }

    public int getHasChat() {
        return hasChat;
    }

    public int getChatId() {
        return chatId;
    }

    public String getChatRoom() {
        return chatRoom;
    }

    public int getContactUserPrimeId() {
        return contactUserPrimeId;
    }

    public int getContactUserAccountId() {
        return contactUserAccountId;
    }

    public String getContactUserSubAccountType() {
        return contactUserSubAccountType;
    }

    public String getContactUserName() {
        return contactUserName;
    }

    public String getContactUserEmail() {
        return contactUserEmail;
    }

    public String getContactUserStatus() {
        return contactUserStatus;
    }

    public String getContactUserAbb() {
        return contactUserAbb;
    }

    public int getContactUserHasProfilePic() {
        return contactUserHasProfilePic;
    }

    public String getContactUserProfilePicLink() {
        return contactUserProfilePicLink;
    }

    public String getContactUserRectanglePicLink() {
        return contactUserRectanglePicLink;
    }

    public int getContactUserOnline() {
        return contactUserOnline;
    }

    public String getContactUserLastSeen() {
        return contactUserLastSeen;
    }

    public int getCurrentUserHasBlocked() {
        return currentUserHasBlocked;
    }

    public int getCurrentUserHasBeenBlocked() {
        return currentUserHasBeenBlocked;
    }

    public int getConnectionRequestId() {
        return connectionRequestId;
    }
}
