package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentLectureModel {
    @SerializedName("1")
    private final int attendanceLectureId;
    @SerializedName("2")
    private final String attendanceTitle;
    @SerializedName("3")
    private final String divisionName;
    @SerializedName("4")
    private final int divisionHasImage;
    @SerializedName("5")
    private final String divisionImageLink;
    @SerializedName("6")
    private final String divisionAbb;
    @SerializedName("7")
    private final int attendanceTaken;
    @SerializedName("8")
    private final String attendanceTimeStart;
    @SerializedName("9")
    private final String attendanceTimeEnd;
    @SerializedName("a")
    private final int attendanceTotal;
    @SerializedName("b")
    private final int attendancePresent;
    @SerializedName("c")
    private final int attendanceAbsent;
    @SerializedName("d")
    private final int isToday;
    @SerializedName("e")
    private final String periodNumber;
    @SerializedName("f")
    private final String subjectTitle;

    public AttendanceStudentLectureModel(int attendanceLectureId, String attendanceTitle, String divisionName,
                                         int divisionHasImage, String divisionImageLink, String divisionAbb,
                                         int attendanceTaken, String attendanceTimeStart, String attendanceTimeEnd,
                                         int attendanceTotal, int attendancePresent, int attendanceAbsent,
                                         int isToday, String periodNumber, String subjectTitle) {
        this.attendanceLectureId = attendanceLectureId;
        this.attendanceTitle = attendanceTitle;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
        this.attendanceTaken = attendanceTaken;
        this.attendanceTimeStart = attendanceTimeStart;
        this.attendanceTimeEnd = attendanceTimeEnd;
        this.attendanceTotal = attendanceTotal;
        this.attendancePresent = attendancePresent;
        this.attendanceAbsent = attendanceAbsent;
        this.isToday = isToday;
        this.periodNumber = periodNumber;
        this.subjectTitle = subjectTitle;
    }

    public int getAttendanceLectureId() {
        return attendanceLectureId;
    }

    public String getAttendanceTitle() {
        return attendanceTitle;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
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

    public int getAttendanceTotal() {
        return attendanceTotal;
    }

    public int getAttendancePresent() {
        return attendancePresent;
    }

    public int getAttendanceAbsent() {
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
}
