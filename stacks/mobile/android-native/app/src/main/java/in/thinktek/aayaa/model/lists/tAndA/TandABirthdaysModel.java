package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandABirthdaysModel {
    @SerializedName("1")
    private final int contactId;
    @SerializedName("2")
    private final int hasChat;
    @SerializedName("3")
    private final int chatId;
    @SerializedName("4")
    private final String chatRoom;
    @SerializedName("5")
    private final int userPrimeId;
    @SerializedName("6")
    private final int userAccountId;
    @SerializedName("7")
    private final String userSubAccountType;
    @SerializedName("8")
    private final String userName;
    @SerializedName("9")
    private final String userEmail;
    @SerializedName("a")
    private final String userStatus;
    @SerializedName("b")
    private final String userAbb;
    @SerializedName("c")
    private final int userHasProfilePic;
    @SerializedName("d")
    private final String userProfilePic;
    @SerializedName("e")
    private final String userProfilePicRectangle;
    @SerializedName("f")
    private final int userOnline;
    @SerializedName("g")
    private final String userLastSeen;
    @SerializedName("h")
    private final int isHoliday;

    public TandABirthdaysModel(int contactId, int hasChat, int chatId,
                               String chatRoom, int userPrimeId, int userAccountId,
                               String userSubAccountType, String userName,
                               String userEmail, String userStatus, String userAbb,
                               int userHasProfilePic, String userProfilePic,
                               String userProfilePicRectangle, int userOnline,
                               String userLastSeen, int isHoliday) {
        this.contactId = contactId;
        this.hasChat = hasChat;
        this.chatId = chatId;
        this.chatRoom = chatRoom;
        this.userPrimeId = userPrimeId;
        this.userAccountId = userAccountId;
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
        this.isHoliday = isHoliday;
    }

    public int getContactId() {
        return contactId;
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

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getUserAccountId() {
        return userAccountId;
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

    public int getIsHoliday() {
        return isHoliday;
    }
}
