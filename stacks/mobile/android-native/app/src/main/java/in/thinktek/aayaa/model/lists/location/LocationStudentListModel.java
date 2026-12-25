package in.thinktek.aayaa.model.lists.location;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LocationStudentListModel {
    @SerializedName("1")
    private final String studentLectureAttendance1;
    @SerializedName("2")
    private final String studentLectureAttendance2;
    @SerializedName("3")
    private final String studentLectureAttendance3;
    @SerializedName("4")
    private final String studentLectureAttendance4;
    @SerializedName("5")
    private final String studentLectureAttendance5;
    @SerializedName("6")
    private final String studentLectureAttendance6;
    @SerializedName("7")
    private final String studentLectureAttendance7;
    @SerializedName("8")
    private final String studentLectureAttendance8;
    @SerializedName("9")
    private final String studentLectureAttendance9;
    @SerializedName("a")
    private final String studentLectureAttendance10;

    @SerializedName("b")
    private final int isInsideSchool;
    @SerializedName("c")
    private final String attendanceTag;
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
    @SerializedName("m")
    private final int studentId;
    @SerializedName("n")
    private final String distanceTag;
    @SerializedName("o")
    private final String classDivisionTag;

    @SerializedName("p")
    private final double userLat;
    @SerializedName("q")
    private final double userLan;

    @SerializedName("r")
    private final String attendanceEmployeeDayTag1;
    @SerializedName("s")
    private final String attendanceEmployeeDayTag2;
    @SerializedName("t")
    private final String attendanceEmployeeDayTag3;
    @SerializedName("u")
    private final String attendanceEmployeeDayTag4;
    @SerializedName("v")
    private final String attendanceEmployeeDayTag5;
    @SerializedName("w")
    private final String attendanceEmployeeDayTag6;
    @SerializedName("x")
    private final String attendanceEmployeeDayTag7;
    @SerializedName("y")
    private final String attendanceEmployeeDayTag8;
    @SerializedName("z")
    private final String attendanceEmployeeDayTag9;
    @SerializedName("0")
    private final String attendanceEmployeeDayTag10;

    public LocationStudentListModel(String studentLectureAttendance1, String studentLectureAttendance2,
                                    String studentLectureAttendance3, String studentLectureAttendance4,
                                    String studentLectureAttendance5, String studentLectureAttendance6,
                                    String studentLectureAttendance7, String studentLectureAttendance8,
                                    String studentLectureAttendance9, String studentLectureAttendance10,
                                    int isInsideSchool, String attendanceTag, int studentIsExpected,
                                    String studentUserName, int studentUserHasImage, String studentUserImageLink,
                                    String studentUserAbb, String studentRollNumber, String studentUserSubAccountType,
                                    int attendanceTaken, int numberOfLectures, int studentId, String distanceTag,
                                    String classDivisionTag, double userLat, double userLan,
                                    String attendanceEmployeeDayTag1, String attendanceEmployeeDayTag2,
                                    String attendanceEmployeeDayTag3, String attendanceEmployeeDayTag4,
                                    String attendanceEmployeeDayTag5, String attendanceEmployeeDayTag6,
                                    String attendanceEmployeeDayTag7, String attendanceEmployeeDayTag8,
                                    String attendanceEmployeeDayTag9, String attendanceEmployeeDayTag10) {
        this.studentLectureAttendance1 = studentLectureAttendance1;
        this.studentLectureAttendance2 = studentLectureAttendance2;
        this.studentLectureAttendance3 = studentLectureAttendance3;
        this.studentLectureAttendance4 = studentLectureAttendance4;
        this.studentLectureAttendance5 = studentLectureAttendance5;
        this.studentLectureAttendance6 = studentLectureAttendance6;
        this.studentLectureAttendance7 = studentLectureAttendance7;
        this.studentLectureAttendance8 = studentLectureAttendance8;
        this.studentLectureAttendance9 = studentLectureAttendance9;
        this.studentLectureAttendance10 = studentLectureAttendance10;
        this.isInsideSchool = isInsideSchool;
        this.attendanceTag = attendanceTag;
        this.studentIsExpected = studentIsExpected;
        this.studentUserName = studentUserName;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentUserAbb = studentUserAbb;
        this.studentRollNumber = studentRollNumber;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.attendanceTaken = attendanceTaken;
        this.numberOfLectures = numberOfLectures;
        this.studentId = studentId;
        this.distanceTag = distanceTag;
        this.classDivisionTag = classDivisionTag;
        this.userLat = userLat;
        this.userLan = userLan;
        this.attendanceEmployeeDayTag1 = attendanceEmployeeDayTag1;
        this.attendanceEmployeeDayTag2 = attendanceEmployeeDayTag2;
        this.attendanceEmployeeDayTag3 = attendanceEmployeeDayTag3;
        this.attendanceEmployeeDayTag4 = attendanceEmployeeDayTag4;
        this.attendanceEmployeeDayTag5 = attendanceEmployeeDayTag5;
        this.attendanceEmployeeDayTag6 = attendanceEmployeeDayTag6;
        this.attendanceEmployeeDayTag7 = attendanceEmployeeDayTag7;
        this.attendanceEmployeeDayTag8 = attendanceEmployeeDayTag8;
        this.attendanceEmployeeDayTag9 = attendanceEmployeeDayTag9;
        this.attendanceEmployeeDayTag10 = attendanceEmployeeDayTag10;
    }

    public String getStudentLectureAttendance1() {
        return studentLectureAttendance1;
    }

    public String getStudentLectureAttendance2() {
        return studentLectureAttendance2;
    }

    public String getStudentLectureAttendance3() {
        return studentLectureAttendance3;
    }

    public String getStudentLectureAttendance4() {
        return studentLectureAttendance4;
    }

    public String getStudentLectureAttendance5() {
        return studentLectureAttendance5;
    }

    public String getStudentLectureAttendance6() {
        return studentLectureAttendance6;
    }

    public String getStudentLectureAttendance7() {
        return studentLectureAttendance7;
    }

    public String getStudentLectureAttendance8() {
        return studentLectureAttendance8;
    }

    public String getStudentLectureAttendance9() {
        return studentLectureAttendance9;
    }

    public String getStudentLectureAttendance10() {
        return studentLectureAttendance10;
    }

    public int getIsInsideSchool() {
        return isInsideSchool;
    }

    public String getAttendanceTag() {
        return attendanceTag;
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

    public int getStudentId() {
        return studentId;
    }

    public String getDistanceTag() {
        return distanceTag;
    }

    public String getClassDivisionTag() {
        return classDivisionTag;
    }

    public double getUserLat() {
        return userLat;
    }

    public double getUserLan() {
        return userLan;
    }

    public String getAttendanceEmployeeDayTag1() {
        return attendanceEmployeeDayTag1;
    }

    public String getAttendanceEmployeeDayTag2() {
        return attendanceEmployeeDayTag2;
    }

    public String getAttendanceEmployeeDayTag3() {
        return attendanceEmployeeDayTag3;
    }

    public String getAttendanceEmployeeDayTag4() {
        return attendanceEmployeeDayTag4;
    }

    public String getAttendanceEmployeeDayTag5() {
        return attendanceEmployeeDayTag5;
    }

    public String getAttendanceEmployeeDayTag6() {
        return attendanceEmployeeDayTag6;
    }

    public String getAttendanceEmployeeDayTag7() {
        return attendanceEmployeeDayTag7;
    }

    public String getAttendanceEmployeeDayTag8() {
        return attendanceEmployeeDayTag8;
    }

    public String getAttendanceEmployeeDayTag9() {
        return attendanceEmployeeDayTag9;
    }

    public String getAttendanceEmployeeDayTag10() {
        return attendanceEmployeeDayTag10;
    }
}
