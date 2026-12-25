package in.thinktek.aayaa.model.lists.home.teacherClass;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClassBirthdayListModel {
    @SerializedName("1")
    private final int studentId;
    @SerializedName("2")
    public String studentName;
    @SerializedName("3")
    public int studentHasImage;
    @SerializedName("4")
    public String studentImageLink;
    @SerializedName("5")
    public String studentAbb;
    @SerializedName("6")
    public String rollNumber;
    @SerializedName("7")
    public String userSubAccountType;

    public ClassBirthdayListModel(int studentId, String studentName, int studentHasImage,
                                  String studentImageLink, String studentAbb,
                                  String rollNumber, String userSubAccountType) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.rollNumber = rollNumber;
        this.userSubAccountType = userSubAccountType;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }
}
