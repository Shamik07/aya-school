package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualTrusteeModel {
    @SerializedName("1")
    private final int trusteeId;
    @SerializedName("2")
    private final String userSubAccountType;

    @SerializedName("3")
    private final int schoolId;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolAbb;
    @SerializedName("6")
    private final int schoolHasImage;
    @SerializedName("7")
    private final String schoolImageLink;

    @SerializedName("8")
    private final String trusteeFirstName;
    @SerializedName("9")
    private final String trusteeMiddleName;
    @SerializedName("a")
    private final String trusteeLastName;
    @SerializedName("b")
    private final String trusteeAbb;
    @SerializedName("c")
    private final int trusteeHasImage;
    @SerializedName("d")
    private final String trusteeImageLink;
    @SerializedName("e")
    private final String trusteePhoneNumber;
    @SerializedName("f")
    private final String trusteeEmailAddress;
    @SerializedName("g")
    private final String trusteeLocalAddress;
    @SerializedName("h")
    private final String trusteeSex;

    @SerializedName("i")
    private final int trusteeReceiveSmsNotification;
    @SerializedName("j")
    private final int trusteeActivateApp;

    @SerializedName("k")
    private final int isDeleted;

    @SerializedName("l")
    private final String createdByUserName;
    @SerializedName("m")
    private final int createdByUserHasImage;
    @SerializedName("n")
    private final String createdByUserImageLink;
    @SerializedName("o")
    private final String createdByUserAbb;
    @SerializedName("p")
    private final String createdByUserSubAccountType;
    @SerializedName("q")
    private final String dateCreated;
    @SerializedName("r")
    private final String dateModified;
    @SerializedName("s")
    private final String jobTitle;
    @SerializedName("t")
    private final String skypeId;

    public IndividualTrusteeModel(int trusteeId, String userSubAccountType, int schoolId,
                                  String schoolName, String schoolAbb, int schoolHasImage,
                                  String schoolImageLink, String trusteeFirstName,
                                  String trusteeMiddleName, String trusteeLastName,
                                  String trusteeAbb, int trusteeHasImage, String trusteeImageLink,
                                  String trusteePhoneNumber, String trusteeEmailAddress,
                                  String trusteeLocalAddress, String trusteeSex,
                                  int trusteeReceiveSmsNotification, int trusteeActivateApp,
                                  int isDeleted, String createdByUserName, int createdByUserHasImage,
                                  String createdByUserImageLink, String createdByUserAbb,
                                  String createdByUserSubAccountType, String dateCreated, String dateModified,
                                  String jobTitle, String skypeId) {
        this.trusteeId = trusteeId;
        this.userSubAccountType = userSubAccountType;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.trusteeFirstName = trusteeFirstName;
        this.trusteeMiddleName = trusteeMiddleName;
        this.trusteeLastName = trusteeLastName;
        this.trusteeAbb = trusteeAbb;
        this.trusteeHasImage = trusteeHasImage;
        this.trusteeImageLink = trusteeImageLink;
        this.trusteePhoneNumber = trusteePhoneNumber;
        this.trusteeEmailAddress = trusteeEmailAddress;
        this.trusteeLocalAddress = trusteeLocalAddress;
        this.trusteeSex = trusteeSex;
        this.trusteeReceiveSmsNotification = trusteeReceiveSmsNotification;
        this.trusteeActivateApp = trusteeActivateApp;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.jobTitle = jobTitle;
        this.skypeId = skypeId;
    }

    public int getTrusteeId() {
        return trusteeId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getTrusteeFirstName() {
        return trusteeFirstName;
    }

    public String getTrusteeMiddleName() {
        return trusteeMiddleName;
    }

    public String getTrusteeLastName() {
        return trusteeLastName;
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

    public String getTrusteePhoneNumber() {
        return trusteePhoneNumber;
    }

    public String getTrusteeEmailAddress() {
        return trusteeEmailAddress;
    }

    public String getTrusteeLocalAddress() {
        return trusteeLocalAddress;
    }

    public String getTrusteeSex() {
        return trusteeSex;
    }

    public int getTrusteeReceiveSmsNotification() {
        return trusteeReceiveSmsNotification;
    }

    public int getTrusteeActivateApp() {
        return trusteeActivateApp;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getSkypeId() {
        return skypeId;
    }
}
