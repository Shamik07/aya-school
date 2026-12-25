package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimePrincipalsModel {
    @SerializedName("1")
    private final int principalId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String principalJobTitle;
    @SerializedName("6")
    private final String principalName;
    @SerializedName("7")
    private final String principalAbb;
    @SerializedName("8")
    private final int principalHasImage;
    @SerializedName("9")
    private final String principalImageLink;
    @SerializedName("a")
    private final int principalReceiveSmsNotification;
    @SerializedName("b")
    private final int principalActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimePrincipalsModel(int principalId, String userSubAccountType,
                                           int userIsOnline, String schoolName, String principalJobTitle,
                                           String principalName, String principalAbb, int principalHasImage,
                                           String principalImageLink, int principalReceiveSmsNotification,
                                           int principalActivateApp, String dateCreatedTag) {
        this.principalId = principalId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.principalJobTitle = principalJobTitle;
        this.principalName = principalName;
        this.principalAbb = principalAbb;
        this.principalHasImage = principalHasImage;
        this.principalImageLink = principalImageLink;
        this.principalReceiveSmsNotification = principalReceiveSmsNotification;
        this.principalActivateApp = principalActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getPrincipalId() {
        return principalId;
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

    public String getPrincipalJobTitle() {
        return principalJobTitle;
    }

    public String getPrincipalName() {
        return principalName;
    }

    public String getPrincipalAbb() {
        return principalAbb;
    }

    public int getPrincipalHasImage() {
        return principalHasImage;
    }

    public String getPrincipalImageLink() {
        return principalImageLink;
    }

    public int getPrincipalReceiveSmsNotification() {
        return principalReceiveSmsNotification;
    }

    public int getPrincipalActivateApp() {
        return principalActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
