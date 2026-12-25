package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSchoolAdminModel {
    @SerializedName("1")
    private final int schoolAdminId;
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
    private final String schoolAdminFirstName;
    @SerializedName("9")
    private final String schoolAdminMiddleName;
    @SerializedName("a")
    private final String schoolAdminLastName;
    @SerializedName("b")
    private final String schoolAdminAbb;
    @SerializedName("c")
    private final int schoolAdminHasImage;
    @SerializedName("d")
    private final String schoolAdminImageLink;
    @SerializedName("e")
    private final String schoolAdminPhoneNumber;
    @SerializedName("f")
    private final String schoolAdminEmailAddress;
    @SerializedName("g")
    private final String schoolAdminLocalAddress;
    @SerializedName("h")
    private final String schoolAdminSex;

    @SerializedName("i")
    private final int schoolAdminReceiveSmsNotification;
    @SerializedName("j")
    private final int schoolAdminActivateApp;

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
    @SerializedName("u")
    private final String schoolAdminDateOfBirth;

    public IndividualSchoolAdminModel(int schoolAdminId, String userSubAccountType, int schoolId,
                                      String schoolName, String schoolAbb, int schoolHasImage,
                                      String schoolImageLink, String schoolAdminFirstName,
                                      String schoolAdminMiddleName, String schoolAdminLastName,
                                      String schoolAdminAbb, int schoolAdminHasImage, String schoolAdminImageLink,
                                      String schoolAdminPhoneNumber, String schoolAdminEmailAddress,
                                      String schoolAdminLocalAddress, String schoolAdminSex,
                                      int schoolAdminReceiveSmsNotification, int schoolAdminActivateApp,
                                      int isDeleted, String createdByUserName, int createdByUserHasImage,
                                      String createdByUserImageLink, String createdByUserAbb,
                                      String createdByUserSubAccountType, String dateCreated, String dateModified,
                                      String jobTitle, String skypeId, String schoolAdminDateOfBirth) {
        this.schoolAdminId = schoolAdminId;
        this.userSubAccountType = userSubAccountType;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolAdminFirstName = schoolAdminFirstName;
        this.schoolAdminMiddleName = schoolAdminMiddleName;
        this.schoolAdminLastName = schoolAdminLastName;
        this.schoolAdminAbb = schoolAdminAbb;
        this.schoolAdminHasImage = schoolAdminHasImage;
        this.schoolAdminImageLink = schoolAdminImageLink;
        this.schoolAdminPhoneNumber = schoolAdminPhoneNumber;
        this.schoolAdminEmailAddress = schoolAdminEmailAddress;
        this.schoolAdminLocalAddress = schoolAdminLocalAddress;
        this.schoolAdminSex = schoolAdminSex;
        this.schoolAdminReceiveSmsNotification = schoolAdminReceiveSmsNotification;
        this.schoolAdminActivateApp = schoolAdminActivateApp;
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
        this.schoolAdminDateOfBirth = schoolAdminDateOfBirth;
    }

    public int getSchoolAdminId() {
        return schoolAdminId;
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

    public String getSchoolAdminFirstName() {
        return schoolAdminFirstName;
    }

    public String getSchoolAdminMiddleName() {
        return schoolAdminMiddleName;
    }

    public String getSchoolAdminLastName() {
        return schoolAdminLastName;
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

    public String getSchoolAdminPhoneNumber() {
        return schoolAdminPhoneNumber;
    }

    public String getSchoolAdminEmailAddress() {
        return schoolAdminEmailAddress;
    }

    public String getSchoolAdminLocalAddress() {
        return schoolAdminLocalAddress;
    }

    public String getSchoolAdminSex() {
        return schoolAdminSex;
    }

    public int getSchoolAdminReceiveSmsNotification() {
        return schoolAdminReceiveSmsNotification;
    }

    public int getSchoolAdminActivateApp() {
        return schoolAdminActivateApp;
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

    public String getSchoolAdminDateOfBirth() {
        return schoolAdminDateOfBirth;
    }
}
