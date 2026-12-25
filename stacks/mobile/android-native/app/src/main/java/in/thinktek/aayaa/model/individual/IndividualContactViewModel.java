package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualContactViewModel {
    @SerializedName("1")
    private final int contactExists;
    @SerializedName("2")
    private final int hasContactRequest;
    @SerializedName("3")
    private final int hasActiveContactRequest;
    @SerializedName("4")
    private final int contactId;
    @SerializedName("5")
    private final int connectionRequestId;
    @SerializedName("6")
    private final int activeConnectionRequestId;

    @SerializedName("7")
    private final String userStatus;
    @SerializedName("a")
    private final String userName;
    @SerializedName("b")
    private final int userHasSquarePic;
    @SerializedName("c")
    private final int userHasRectanglePic;
    @SerializedName("d")
    private final String userSquarePicLink;

    @SerializedName("e")
    private final String userRectanglePicLink;
    @SerializedName("f")
    private final String userAbb;

    @SerializedName("g")
    private final int isBlocked;
    @SerializedName("h")
    private final String email;
    @SerializedName("i")
    private final int contactIdExistsInChat;
    @SerializedName("j")
    private final int chatId;
    @SerializedName("k")
    private final String chatRoom;

    @SerializedName("l")
    private final int contactUserPrimeId;
    @SerializedName("m")
    private final int contactUserAccountId;
    @SerializedName("n")
    private final String contactUserSubAccountType;

    @SerializedName("o")
    private final int isBlockedByContactUser;

    public IndividualContactViewModel(int contactExists, int hasContactRequest, int hasActiveContactRequest,
                                      int contactId, int connectionRequestId, int activeConnectionRequestId,
                                      String userStatus, String userName, int userHasSquarePic,
                                      int userHasRectanglePic, String userSquarePicLink, String userRectanglePicLink,
                                      String userAbb, int isBlocked, String email, int contactIdExistsInChat,
                                      int chatId, String chatRoom, int contactUserPrimeId,
                                      int contactUserAccountId, String contactUserSubAccountType,
                                      int isBlockedByContactUser) {
        this.contactExists = contactExists;
        this.hasContactRequest = hasContactRequest;
        this.hasActiveContactRequest = hasActiveContactRequest;
        this.contactId = contactId;
        this.connectionRequestId = connectionRequestId;
        this.activeConnectionRequestId = activeConnectionRequestId;
        this.userStatus = userStatus;
        this.userName = userName;
        this.userHasSquarePic = userHasSquarePic;
        this.userHasRectanglePic = userHasRectanglePic;
        this.userSquarePicLink = userSquarePicLink;
        this.userRectanglePicLink = userRectanglePicLink;
        this.userAbb = userAbb;
        this.isBlocked = isBlocked;
        this.email = email;
        this.contactIdExistsInChat = contactIdExistsInChat;
        this.chatId = chatId;
        this.chatRoom = chatRoom;
        this.contactUserPrimeId = contactUserPrimeId;
        this.contactUserAccountId = contactUserAccountId;
        this.contactUserSubAccountType = contactUserSubAccountType;
        this.isBlockedByContactUser = isBlockedByContactUser;
    }

    public int getContactExists() {
        return contactExists;
    }

    public int getHasContactRequest() {
        return hasContactRequest;
    }

    public int getHasActiveContactRequest() {
        return hasActiveContactRequest;
    }

    public int getContactId() {
        return contactId;
    }

    public int getConnectionRequestId() {
        return connectionRequestId;
    }

    public int getActiveConnectionRequestId() {
        return activeConnectionRequestId;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasSquarePic() {
        return userHasSquarePic;
    }

    public int getUserHasRectanglePic() {
        return userHasRectanglePic;
    }

    public String getUserSquarePicLink() {
        return userSquarePicLink;
    }

    public String getUserRectanglePicLink() {
        return userRectanglePicLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getIsBlocked() {
        return isBlocked;
    }

    public String getEmail() {
        return email;
    }

    public int getContactIdExistsInChat() {
        return contactIdExistsInChat;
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

    public int getIsBlockedByContactUser() {
        return isBlockedByContactUser;
    }
}
