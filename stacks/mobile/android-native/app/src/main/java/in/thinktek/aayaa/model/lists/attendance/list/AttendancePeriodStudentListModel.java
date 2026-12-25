package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendancePeriodStudentListModel {

    @SerializedName("1")
    private final String studentDayAttendance1;
    @SerializedName("2")
    private final String studentDayAttendance2;
    @SerializedName("3")
    private final String studentDayAttendance3;
    @SerializedName("4")
    private final String studentDayAttendance4;
    @SerializedName("5")
    private final String studentDayAttendance5;
    @SerializedName("6")
    private final String studentDayAttendance6;
    @SerializedName("7")
    private final String studentDayAttendance7;
    @SerializedName("8")
    private final String studentDayAttendance8;
    @SerializedName("9")
    private final String studentDayAttendance9;
    @SerializedName("a")
    private final String studentDayAttendance10;

    @SerializedName("b")
    private final int attendancePeriodStudentListId;
    @SerializedName("c")
    private final int studentIsPresent;
    @SerializedName("d")
    private final int studentIsExpected;
    @SerializedName("e")
    private final String studentUserName;
    @SerializedName("f")
    private final int studentUserHasImage;
    @SerializedName("g")
    private final String studentUserImageLink;
    @SerializedName("h")
    private final String studentUserAbb;
    @SerializedName("i")
    private final String studentRollNumber;
    @SerializedName("j")
    private final String studentUserSubAccountType;
    @SerializedName("k")
    private final int attendanceTaken;
    @SerializedName("l")
    private final int numberOfLectures;

    public AttendancePeriodStudentListModel(String studentDayAttendance1, String studentDayAttendance2,
                                            String studentDayAttendance3, String studentDayAttendance4,
                                            String studentDayAttendance5, String studentDayAttendance6,
                                            String studentDayAttendance7, String studentDayAttendance8,
                                            String studentDayAttendance9, String studentDayAttendance10,
                                            int attendancePeriodStudentListId, int studentIsPresent,
                                            int studentIsExpected, String studentUserName,
                                            int studentUserHasImage, String studentUserImageLink,
                                            String studentUserAbb, String studentRollNumber,
                                            String studentUserSubAccountType, int attendanceTaken,
                                            int numberOfLectures) {
        this.studentDayAttendance1 = studentDayAttendance1;
        this.studentDayAttendance2 = studentDayAttendance2;
        this.studentDayAttendance3 = studentDayAttendance3;
        this.studentDayAttendance4 = studentDayAttendance4;
        this.studentDayAttendance5 = studentDayAttendance5;
        this.studentDayAttendance6 = studentDayAttendance6;
        this.studentDayAttendance7 = studentDayAttendance7;
        this.studentDayAttendance8 = studentDayAttendance8;
        this.studentDayAttendance9 = studentDayAttendance9;
        this.studentDayAttendance10 = studentDayAttendance10;
        this.attendancePeriodStudentListId = attendancePeriodStudentListId;
        this.studentIsPresent = studentIsPresent;
        this.studentIsExpected = studentIsExpected;
        this.studentUserName = studentUserName;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentUserAbb = studentUserAbb;
        this.studentRollNumber = studentRollNumber;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.attendanceTaken = attendanceTaken;
        this.numberOfLectures = numberOfLectures;
    }

    public String getStudentDayAttendance1() {
        return studentDayAttendance1;
    }

    public String getStudentDayAttendance2() {
        return studentDayAttendance2;
    }

    public String getStudentDayAttendance3() {
        return studentDayAttendance3;
    }

    public String getStudentDayAttendance4() {
        return studentDayAttendance4;
    }

    public String getStudentDayAttendance5() {
        return studentDayAttendance5;
    }

    public String getStudentDayAttendance6() {
        return studentDayAttendance6;
    }

    public String getStudentDayAttendance7() {
        return studentDayAttendance7;
    }

    public String getStudentDayAttendance8() {
        return studentDayAttendance8;
    }

    public String getStudentDayAttendance9() {
        return studentDayAttendance9;
    }

    public String getStudentDayAttendance10() {
        return studentDayAttendance10;
    }

    public int getAttendancePeriodStudentListId() {
        return attendancePeriodStudentListId;
    }

    public int getStudentIsPresent() {
        return studentIsPresent;
    }

    public int getStudentIsExpected() {
        return studentIsExpected;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public int getNumberOfLectures() {
        return numberOfLectures;
    }
}
