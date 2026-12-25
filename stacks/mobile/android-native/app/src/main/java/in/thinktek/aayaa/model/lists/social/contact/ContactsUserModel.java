package in.thinktek.aayaa.model.lists.social.contact;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ContactsUserModel {
    @SerializedName("1")
    private final int contactId;
    @SerializedName("2")
    private final int isFixed;
    @SerializedName("3")
    private final int hasChat;
    @SerializedName("4")
    private final int chatId;
    @SerializedName("5")
    private final String chatRoom;
    @SerializedName("6")
    private final String userSubAccountType;
    @SerializedName("7")
    private final String userName;
    @SerializedName("8")
    private final String userEmail;
    @SerializedName("9")
    private final String userStatus;
    @SerializedName("a")
    private final String userAbb;
    @SerializedName("b")
    private final int userHasProfilePic;
    @SerializedName("c")
    private final String userProfilePic;
    @SerializedName("d")
    private final String userProfilePicRectangle;
    @SerializedName("e")
    private final int userOnline;
    @SerializedName("f")
    private final String userLastSeen;
    @SerializedName("g")
    private final int userPrimeId;
    @SerializedName("h")
    private final int userAccountId;

    public ContactsUserModel(int contactId, int isFixed, int hasChat, int chatId,
                             String chatRoom, String userSubAccountType, String userName,
                             String userEmail, String userStatus, String userAbb,
                             int userHasProfilePic, String userProfilePic, String userProfilePicRectangle,
                             int userOnline, String userLastSeen, int userPrimeId,
                             int userAccountId) {
        this.contactId = contactId;
        this.isFixed = isFixed;
        this.hasChat = hasChat;
        this.chatId = chatId;
        this.chatRoom = chatRoom;
        this.userSubAccountType = userSubAccountType;
        this.userName = userName;
        this.userEmail = userEmail;
        this.userStatus = userStatus;
        this.userAbb = userAbb;
        this.userHasProfilePic = userHasProfilePic;
        this.userProfilePic = userProfilePic;
        this.userProfilePicRectangle = userProfilePicRectangle;
        this.userOnline = userOnline;
        this.userLastSeen = userLastSeen;
        this.userPrimeId = userPrimeId;
        this.userAccountId = userAccountId;
    }

    public int getContactId() {
        return contactId;
    }

    public int getIsFixed() {
        return isFixed;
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

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getUserHasProfilePic() {
        return userHasProfilePic;
    }

    public String getUserProfilePic() {
        return userProfilePic;
    }

    public String getUserProfilePicRectangle() {
        return userProfilePicRectangle;
    }

    public int getUserOnline() {
        return userOnline;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getUserAccountId() {
        return userAccountId;
    }
}
