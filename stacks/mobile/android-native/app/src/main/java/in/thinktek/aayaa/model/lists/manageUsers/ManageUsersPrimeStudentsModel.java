package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeStudentsModel {
    @SerializedName("1")
    private final int studentId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolCourseYearName;
    @SerializedName("6")
    private final String studentName;
    @SerializedName("7")
    private final String studentAbb;
    @SerializedName("8")
    private final int studentHasImage;
    @SerializedName("9")
    private final String studentImageLink;
    @SerializedName("a")
    private final int studentReceiveSmsNotification;
    @SerializedName("b")
    private final int studentActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeStudentsModel(int studentId, String userSubAccountType, int userIsOnline,
                                         String schoolName, String schoolCourseYearName,
                                         String studentName, String studentAbb, int studentHasImage,
                                         String studentImageLink, int studentReceiveSmsNotification,
                                         int studentActivateApp, String dateCreatedTag) {
        this.studentId = studentId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.schoolCourseYearName = schoolCourseYearName;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentReceiveSmsNotification = studentReceiveSmsNotification;
        this.studentActivateApp = studentActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getStudentId() {
        return studentId;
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

    public String getStudentName() {
        return studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public int getStudentReceiveSmsNotification() {
        return studentReceiveSmsNotification;
    }

    public int getStudentActivateApp() {
        return studentActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
