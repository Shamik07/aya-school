package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeTeachersModel {
    @SerializedName("1")
    private final int teacherId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String teacherJobTitle;
    @SerializedName("6")
    private final String teacherName;
    @SerializedName("7")
    private final String teacherAbb;
    @SerializedName("8")
    private final int teacherHasImage;
    @SerializedName("9")
    private final String teacherImageLink;
    @SerializedName("a")
    private final int teacherReceiveSmsNotification;
    @SerializedName("b")
    private final int teacherActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeTeachersModel(int teacherId, String userSubAccountType,
                                         int userIsOnline, String schoolName, String teacherJobTitle,
                                         String teacherName, String teacherAbb, int teacherHasImage,
                                         String teacherImageLink, int teacherReceiveSmsNotification,
                                         int teacherActivateApp, String dateCreatedTag) {
        this.teacherId = teacherId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.teacherJobTitle = teacherJobTitle;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherReceiveSmsNotification = teacherReceiveSmsNotification;
        this.teacherActivateApp = teacherActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getTeacherId() {
        return teacherId;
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

    public String getTeacherJobTitle() {
        return teacherJobTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getTeacherReceiveSmsNotification() {
        return teacherReceiveSmsNotification;
    }

    public int getTeacherActivateApp() {
        return teacherActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
