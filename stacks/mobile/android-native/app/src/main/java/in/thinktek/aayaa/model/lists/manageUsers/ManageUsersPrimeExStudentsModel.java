package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 26-09-2017.
 */

public class ManageUsersPrimeExStudentsModel {
    @SerializedName("1")
    private final int exStudentId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String yearName;
    @SerializedName("6")
    private final String exStudentName;
    @SerializedName("7")
    private final String exStudentAbb;
    @SerializedName("8")
    private final int exStudentHasImage;
    @SerializedName("9")
    private final String exStudentImageLink;
    @SerializedName("a")
    private final int exStudentReceiveSmsNotification;
    @SerializedName("b")
    private final int exStudentActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeExStudentsModel(int exStudentId, String userSubAccountType, int userIsOnline,
                                           String schoolName, String yearName, String exStudentName,
                                           String exStudentAbb, int exStudentHasImage, String exStudentImageLink,
                                           int exStudentReceiveSmsNotification, int exStudentActivateApp,
                                           String dateCreatedTag) {
        this.exStudentId = exStudentId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.yearName = yearName;
        this.exStudentName = exStudentName;
        this.exStudentAbb = exStudentAbb;
        this.exStudentHasImage = exStudentHasImage;
        this.exStudentImageLink = exStudentImageLink;
        this.exStudentReceiveSmsNotification = exStudentReceiveSmsNotification;
        this.exStudentActivateApp = exStudentActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getExStudentId() {
        return exStudentId;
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

    public String getYearName() {
        return yearName;
    }

    public String getExStudentName() {
        return exStudentName;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public String getExStudentImageLink() {
        return exStudentImageLink;
    }

    public int getExStudentReceiveSmsNotification() {
        return exStudentReceiveSmsNotification;
    }

    public int getExStudentActivateApp() {
        return exStudentActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}