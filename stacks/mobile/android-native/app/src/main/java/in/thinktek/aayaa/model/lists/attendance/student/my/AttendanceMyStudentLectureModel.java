package in.thinktek.aayaa.model.lists.attendance.student.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyStudentLectureModel {

    @SerializedName("2")
    private final String attendanceTitle;
    @SerializedName("3")
    private final String teacherName;
    @SerializedName("4")
    private final int teacherHasImage;
    @SerializedName("5")
    private final String teacherImageLink;
    @SerializedName("6")
    private final String teacherAbb;
    @SerializedName("7")
    private final int attendanceTaken;
    @SerializedName("8")
    private final String attendanceTimeStart;
    @SerializedName("9")
    private final String attendanceTimeEnd;
    @SerializedName("a")
    private final String attendanceTotal;
    @SerializedName("b")
    private final String attendancePresent;
    @SerializedName("c")
    private final String attendanceAbsent;
    @SerializedName("d")
    private final int isToday;
    @SerializedName("e")
    private final String periodNumber;
    @SerializedName("f")
    private final String subjectTitle;
    @SerializedName("g")
    private final int attendanceState;
    @SerializedName("h")
    private final String subjectImageLink;
    @SerializedName("i")
    private final String subjectAbb;
    @SerializedName("j")
    private final int subjectHasImage;
    @SerializedName("k")
    private final int sessionId;
    @SerializedName("l")
    private final String lateBy;
    @SerializedName("m")
    private final String attendanceDate;

    public AttendanceMyStudentLectureModel(String attendanceTitle, String teacherName, int teacherHasImage,
                                           String teacherImageLink, String teacherAbb, int attendanceTaken,
                                           String attendanceTimeStart, String attendanceTimeEnd, String attendanceTotal,
                                           String attendancePresent, String attendanceAbsent, int isToday,
                                           String periodNumber, String subjectTitle, int attendanceState,
                                           String subjectImageLink, String subjectAbb, int subjectHasImage,
                                           int sessionId, String lateBy, String attendanceDate) {
        this.attendanceTitle = attendanceTitle;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.attendanceTaken = attendanceTaken;
        this.attendanceTimeStart = attendanceTimeStart;
        this.attendanceTimeEnd = attendanceTimeEnd;
        this.attendanceTotal = attendanceTotal;
        this.attendancePresent = attendancePresent;
        this.attendanceAbsent = attendanceAbsent;
        this.isToday = isToday;
        this.periodNumber = periodNumber;
        this.subjectTitle = subjectTitle;
        this.attendanceState = attendanceState;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.sessionId = sessionId;
        this.lateBy = lateBy;
        this.attendanceDate = attendanceDate;
    }

    public String getAttendanceTitle() {
        return attendanceTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public String getAttendanceTimeStart() {
        return attendanceTimeStart;
    }

    public String getAttendanceTimeEnd() {
        return attendanceTimeEnd;
    }

    public String getAttendanceTotal() {
        return attendanceTotal;
    }

    public String getAttendancePresent() {
        return attendancePresent;
    }

    public String getAttendanceAbsent() {
        return attendanceAbsent;
    }

    public int getIsToday() {
        return isToday;
    }

    public String getPeriodNumber() {
        return periodNumber;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getAttendanceState() {
        return attendanceState;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getLateBy() {
        return lateBy;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }
}
