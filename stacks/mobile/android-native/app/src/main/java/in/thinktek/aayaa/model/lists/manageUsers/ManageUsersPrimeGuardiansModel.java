package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 26-09-2017.
 */

public class ManageUsersPrimeGuardiansModel {
    @SerializedName("1")
    private final int guardianId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolCourseYearName;
    @SerializedName("6")
    private final String guardianName;
    @SerializedName("7")
    private final String guardianAbb;
    @SerializedName("8")
    private final int guardianHasImage;
    @SerializedName("9")
    private final String guardianImageLink;
    @SerializedName("a")
    private final int guardianReceiveSmsNotification;
    @SerializedName("b")
    private final int guardianActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;
    @SerializedName("d")
    private final String studentName;
    @SerializedName("e")
    private final String studentUserSubAccountType;

    public ManageUsersPrimeGuardiansModel(int guardianId, String userSubAccountType, int userIsOnline,
                                          String schoolName, String schoolCourseYearName, String guardianName,
                                          String guardianAbb, int guardianHasImage, String guardianImageLink,
                                          int guardianReceiveSmsNotification, int guardianActivateApp, String dateCreatedTag,
                                          String studentName, String studentUserSubAccountType) {
        this.guardianId = guardianId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.schoolCourseYearName = schoolCourseYearName;
        this.guardianName = guardianName;
        this.guardianAbb = guardianAbb;
        this.guardianHasImage = guardianHasImage;
        this.guardianImageLink = guardianImageLink;
        this.guardianReceiveSmsNotification = guardianReceiveSmsNotification;
        this.guardianActivateApp = guardianActivateApp;
        this.dateCreatedTag = dateCreatedTag;
        this.studentName = studentName;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getGuardianId() {
        return guardianId;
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

    public String getSchoolCourseYearName() {
        return schoolCourseYearName;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public int getGuardianReceiveSmsNotification() {
        return guardianReceiveSmsNotification;
    }

    public int getGuardianActivateApp() {
        return guardianActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }
}