package in.thinktek.aayaa.model.lists.social.contact;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ContactsRequestsModel {
    @SerializedName("1")
    private final int contactRequestId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final String userName;
    @SerializedName("4")
    private final String userEmail;
    @SerializedName("5")
    private final String userStatus;
    @SerializedName("6")
    private final String userAbb;
    @SerializedName("7")
    private final int userHasProfilePic;
    @SerializedName("8")
    private final String userProfilePic;
    @SerializedName("9")
    private final String userProfilePicRectangle;
    @SerializedName("a")
    private final int userOnline;
    @SerializedName("b")
    private final String userLastSeen;
    @SerializedName("c")
    private final int userPrimeId;
    @SerializedName("d")
    private final int userAccountId;

    public ContactsRequestsModel(int contactRequestId, String userSubAccountType, String userName,
                                 String userEmail, String userStatus, String userAbb,
                                 int userHasProfilePic, String userProfilePic, String userProfilePicRectangle,
                                 int userOnline, String userLastSeen, int userPrimeId,
                                 int userAccountId) {
        this.contactRequestId = contactRequestId;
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

    public int getContactRequestId() {
        return contactRequestId;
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
