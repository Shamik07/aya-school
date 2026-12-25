package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeTrusteesModel {
    @SerializedName("1")
    private final int trusteeId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String trusteeJobTitle;
    @SerializedName("6")
    private final String trusteeName;
    @SerializedName("7")
    private final String trusteeAbb;
    @SerializedName("8")
    private final int trusteeHasImage;
    @SerializedName("9")
    private final String trusteeImageLink;
    @SerializedName("a")
    private final int trusteeReceiveSmsNotification;
    @SerializedName("b")
    private final int trusteeActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeTrusteesModel(int trusteeId, String userSubAccountType, int userIsOnline,
                                         String schoolName, String trusteeJobTitle, String trusteeName,
                                         String trusteeAbb, int trusteeHasImage, String trusteeImageLink,
                                         int trusteeReceiveSmsNotification, int trusteeActivateApp,
                                         String dateCreatedTag) {
        this.trusteeId = trusteeId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.trusteeJobTitle = trusteeJobTitle;
        this.trusteeName = trusteeName;
        this.trusteeAbb = trusteeAbb;
        this.trusteeHasImage = trusteeHasImage;
        this.trusteeImageLink = trusteeImageLink;
        this.trusteeReceiveSmsNotification = trusteeReceiveSmsNotification;
        this.trusteeActivateApp = trusteeActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getTrusteeId() {
        return trusteeId;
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

    public String getTrusteeJobTitle() {
        return trusteeJobTitle;
    }

    public String getTrusteeName() {
        return trusteeName;
    }

    public String getTrusteeAbb() {
        return trusteeAbb;
    }

    public int getTrusteeHasImage() {
        return trusteeHasImage;
    }

    public String getTrusteeImageLink() {
        return trusteeImageLink;
    }

    public int getTrusteeReceiveSmsNotification() {
        return trusteeReceiveSmsNotification;
    }

    public int getTrusteeActivateApp() {
        return trusteeActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
