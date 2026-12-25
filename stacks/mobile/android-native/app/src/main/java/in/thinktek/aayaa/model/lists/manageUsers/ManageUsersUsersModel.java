package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersUsersModel {
    @SerializedName("1")
    private final String userId;
    @SerializedName("2")
    private final String userName;
    @SerializedName("3")
    private final String userPhone;
    @SerializedName("4")
    private final String userEmail;
    @SerializedName("5")
    private final String userAbb;
    @SerializedName("6")
    private final String userDateCreated;
    @SerializedName("7")
    private final int userHasImage;
    @SerializedName("8")
    private final String userImageLink;
    @SerializedName("9")
    private final int userIsOnline;
    @SerializedName("a")
    private final int userIsPrime;
    @SerializedName("b")
    private final int userIsBlocked;
    @SerializedName("c")
    private final String userLastSeen;
    @SerializedName("d")
    private final int userOtpVerified;
    @SerializedName("e")
    private final String userAppVersion;
    @SerializedName("f")
    private final String primaryUserAccountType;
    @SerializedName("g")
    private final String schoolName;

    public ManageUsersUsersModel(String userId, String userName, String userPhone,
                                 String userEmail, String userAbb, String userDateCreated,
                                 int userHasImage, String userImageLink, int userIsOnline,
                                 int userIsPrime, int userIsBlocked, String userLastSeen,
                                 int userOtpVerified, String userAppVersion, String primaryUserAccountType,
                                 String schoolName) {
        this.userId = userId;
        this.userName = userName;
        this.userPhone = userPhone;
        this.userEmail = userEmail;
        this.userAbb = userAbb;
        this.userDateCreated = userDateCreated;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userIsOnline = userIsOnline;
        this.userIsPrime = userIsPrime;
        this.userIsBlocked = userIsBlocked;
        this.userLastSeen = userLastSeen;
        this.userOtpVerified = userOtpVerified;
        this.userAppVersion = userAppVersion;
        this.primaryUserAccountType = primaryUserAccountType;
        this.schoolName = schoolName;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getUserDateCreated() {
        return userDateCreated;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public int getUserIsPrime() {
        return userIsPrime;
    }

    public int getUserIsBlocked() {
        return userIsBlocked;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public int getUserOtpVerified() {
        return userOtpVerified;
    }

    public String getUserAppVersion() {
        return userAppVersion;
    }

    public String getPrimaryUserAccountType() {
        return primaryUserAccountType;
    }

    public String getSchoolName() {
        return schoolName;
    }
}
