package in.thinktek.aayaa.model.lists.attendance.employee.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyEmployeeHourlyModel {

    @SerializedName("2")
    private final String attendanceTitle;
    @SerializedName("3")
    private final int attendanceTaken;
    @SerializedName("4")
    private final String attendanceTimeStart;
    @SerializedName("5")
    private final String attendanceTimeEnd;
    @SerializedName("6")
    private final int attendanceTotal;
    @SerializedName("7")
    private final int attendancePresent;
    @SerializedName("8")
    private final int attendanceAbsent;
    @SerializedName("9")
    private final int hourOfAttendance;
    @SerializedName("a")
    private final int isToday;
    @SerializedName("b")
    private final String dateTag;
    @SerializedName("c")
    private final int attendanceState;
    @SerializedName("d")
    private final String lateBy;

    public AttendanceMyEmployeeHourlyModel(String attendanceTitle, int attendanceTaken,
                                           String attendanceTimeStart, String attendanceTimeEnd,
                                           int attendanceTotal, int attendancePresent,
                                           int attendanceAbsent, int hourOfAttendance,
                                           int isToday, String dateTag, int attendanceState,
                                           String lateBy) {
        this.attendanceTitle = attendanceTitle;
        this.attendanceTaken = attendanceTaken;
        this.attendanceTimeStart = attendanceTimeStart;
        this.attendanceTimeEnd = attendanceTimeEnd;
        this.attendanceTotal = attendanceTotal;
        this.attendancePresent = attendancePresent;
        this.attendanceAbsent = attendanceAbsent;
        this.hourOfAttendance = hourOfAttendance;
        this.isToday = isToday;
        this.dateTag = dateTag;
        this.attendanceState = attendanceState;
        this.lateBy = lateBy;
    }

    public String getAttendanceTitle() {
        return attendanceTitle;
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

    public int getHourOfAttendance() {
        return hourOfAttendance;
    }

    public int getIsToday() {
        return isToday;
    }

    public String getDateTag() {
        return dateTag;
    }

    public int getAttendanceState() {
        return attendanceState;
    }

    public String getLateBy() {
        return lateBy;
    }
}
