package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeSchoolAdminsModel {
    @SerializedName("1")
    private final int schoolAdminId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolAdminJobTitle;
    @SerializedName("6")
    private final String schoolAdminName;
    @SerializedName("7")
    private final String schoolAdminAbb;
    @SerializedName("8")
    private final int schoolAdminHasImage;
    @SerializedName("9")
    private final String schoolAdminImageLink;
    @SerializedName("a")
    private final int schoolAdminReceiveSmsNotification;
    @SerializedName("b")
    private final int schoolAdminActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeSchoolAdminsModel(int schoolAdminId, String userSubAccountType, int userIsOnline,
                                             String schoolName, String schoolAdminJobTitle, String schoolAdminName,
                                             String schoolAdminAbb, int schoolAdminHasImage, String schoolAdminImageLink,
                                             int schoolAdminReceiveSmsNotification, int schoolAdminActivateApp,
                                             String dateCreatedTag) {
        this.schoolAdminId = schoolAdminId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.schoolAdminJobTitle = schoolAdminJobTitle;
        this.schoolAdminName = schoolAdminName;
        this.schoolAdminAbb = schoolAdminAbb;
        this.schoolAdminHasImage = schoolAdminHasImage;
        this.schoolAdminImageLink = schoolAdminImageLink;
        this.schoolAdminReceiveSmsNotification = schoolAdminReceiveSmsNotification;
        this.schoolAdminActivateApp = schoolAdminActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getSchoolAdminId() {
        return schoolAdminId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAdminJobTitle() {
        return schoolAdminJobTitle;
    }

    public String getSchoolAdminName() {
        return schoolAdminName;
    }

    public String getSchoolAdminAbb() {
        return schoolAdminAbb;
    }

    public int getSchoolAdminHasImage() {
        return schoolAdminHasImage;
    }

    public String getSchoolAdminImageLink() {
        return schoolAdminImageLink;
    }

    public int getSchoolAdminReceiveSmsNotification() {
        return schoolAdminReceiveSmsNotification;
    }

    public int getSchoolAdminActivateApp() {
        return schoolAdminActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
