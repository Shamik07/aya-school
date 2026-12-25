package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDefaulterStudentsModel {

    @SerializedName("1")
    private final int defaultersListStudentId;
    @SerializedName("2")
    private final int studentId;

    @SerializedName("3")
    private final int totalLectures;
    @SerializedName("4")
    private final int lecturesAttended;

    @SerializedName("5")
    private final String studentName;
    @SerializedName("6")
    private final String studentUserSubAccountType;
    @SerializedName("7")
    private final String studentAbb;
    @SerializedName("8")
    private final int studentHasImage;
    @SerializedName("9")
    private final String studentImageLink;
    @SerializedName("a")
    private final String studentPhoneNumber;

    @SerializedName("b")
    private final int attendancePercentage;

    public AttendanceDefaulterStudentsModel(int defaultersListStudentId, int studentId, int totalLectures,
                                            int lecturesAttended, String studentName, String studentUserSubAccountType,
                                            String studentAbb, int studentHasImage, String studentImageLink,
                                            String studentPhoneNumber, int attendancePercentage) {
        this.defaultersListStudentId = defaultersListStudentId;
        this.studentId = studentId;
        this.totalLectures = totalLectures;
        this.lecturesAttended = lecturesAttended;
        this.studentName = studentName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentAbb = studentAbb;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentPhoneNumber = studentPhoneNumber;
        this.attendancePercentage = attendancePercentage;
    }

    public int getDefaultersListStudentId() {
        return defaultersListStudentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getTotalLectures() {
        return totalLectures;
    }

    public int getLecturesAttended() {
        return lecturesAttended;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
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

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public int getAttendancePercentage() {
        return attendancePercentage;
    }
}
