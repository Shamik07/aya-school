package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDailyStudentListModel {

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
    private final int studentDayTag1;
    @SerializedName("c")
    private final int studentDayTag2;
    @SerializedName("d")
    private final int studentDayTag3;
    @SerializedName("e")
    private final int studentDayTag4;
    @SerializedName("f")
    private final int studentDayTag5;
    @SerializedName("g")
    private final int studentDayTag6;
    @SerializedName("h")
    private final int studentDayTag7;
    @SerializedName("i")
    private final int studentDayTag8;
    @SerializedName("j")
    private final int studentDayTag9;
    @SerializedName("k")
    private final int studentDayTag10;

    @SerializedName("l")
    private final String studentUserName;
    @SerializedName("m")
    private final String studentUserAbb;
    @SerializedName("n")
    private final int studentUserHasImage;
    @SerializedName("o")
    private final String studentUserImageLink;
    @SerializedName("p")
    private final String studentUserSubAccountType;
    @SerializedName("q")
    private final int studentIsExpected;
    @SerializedName("r")
    private final String studentRollNumber;
    @SerializedName("s")
    private final int attendanceDailyStudentListId;
    @SerializedName("t")
    private final int attendanceTaken;
    @SerializedName("u")
    private final int studentIsPresent;

    public AttendanceDailyStudentListModel(String studentDayAttendance1, String studentDayAttendance2, String studentDayAttendance3,
                                           String studentDayAttendance4, String studentDayAttendance5, String studentDayAttendance6,
                                           String studentDayAttendance7, String studentDayAttendance8, String studentDayAttendance9,
                                           String studentDayAttendance10, int studentDayTag1, int studentDayTag2,
                                           int studentDayTag3, int studentDayTag4, int studentDayTag5,
                                           int studentDayTag6, int studentDayTag7, int studentDayTag8,
                                           int studentDayTag9, int studentDayTag10, String studentUserName,
                                           String studentUserAbb, int studentUserHasImage, String studentUserImageLink,
                                           String studentUserSubAccountType, int studentIsExpected, String studentRollNumber,
                                           int attendanceDailyStudentListId, int attendanceTaken, int studentIsPresent) {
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
        this.studentDayTag1 = studentDayTag1;
        this.studentDayTag2 = studentDayTag2;
        this.studentDayTag3 = studentDayTag3;
        this.studentDayTag4 = studentDayTag4;
        this.studentDayTag5 = studentDayTag5;
        this.studentDayTag6 = studentDayTag6;
        this.studentDayTag7 = studentDayTag7;
        this.studentDayTag8 = studentDayTag8;
        this.studentDayTag9 = studentDayTag9;
        this.studentDayTag10 = studentDayTag10;
        this.studentUserName = studentUserName;
        this.studentUserAbb = studentUserAbb;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentIsExpected = studentIsExpected;
        this.studentRollNumber = studentRollNumber;
        this.attendanceDailyStudentListId = attendanceDailyStudentListId;
        this.attendanceTaken = attendanceTaken;
        this.studentIsPresent = studentIsPresent;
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

    public int getStudentDayTag1() {
        return studentDayTag1;
    }

    public int getStudentDayTag2() {
        return studentDayTag2;
    }

    public int getStudentDayTag3() {
        return studentDayTag3;
    }

    public int getStudentDayTag4() {
        return studentDayTag4;
    }

    public int getStudentDayTag5() {
        return studentDayTag5;
    }

    public int getStudentDayTag6() {
        return studentDayTag6;
    }

    public int getStudentDayTag7() {
        return studentDayTag7;
    }

    public int getStudentDayTag8() {
        return studentDayTag8;
    }

    public int getStudentDayTag9() {
        return studentDayTag9;
    }

    public int getStudentDayTag10() {
        return studentDayTag10;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentIsExpected() {
        return studentIsExpected;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public int getAttendanceDailyStudentListId() {
        return attendanceDailyStudentListId;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public int getStudentIsPresent() {
        return studentIsPresent;
    }
}
