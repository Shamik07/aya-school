package in.thinktek.aayaa.model.lists.attendance.student.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyStudentDailyModel {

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
    private final String attendanceTotal;
    @SerializedName("b")
    private final String attendancePresent;
    @SerializedName("c")
    private final String attendanceAbsent;
    @SerializedName("d")
    private final int isToday;
    @SerializedName("e")
    private final int attendanceState;
    @SerializedName("f")
    private final String lateBy;

    public AttendanceMyStudentDailyModel(String attendanceTitle, String divisionName, int divisionHasImage,
                                         String divisionImageLink, String divisionAbb, int attendanceTaken,
                                         String attendanceTimeStart, String attendanceTimeEnd, String attendanceTotal,
                                         String attendancePresent, String attendanceAbsent, int isToday,
                                         int attendanceState, String lateBy) {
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
        this.attendanceState = attendanceState;
        this.lateBy = lateBy;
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

    public int getAttendanceState() {
        return attendanceState;
    }

    public String getLateBy() {
        return lateBy;
    }
}
