package in.thinktek.aayaa.model.lists.attendance.employee.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyEmployeeDailyModel {

    @SerializedName("2")
    private final String attendanceTitle;
    @SerializedName("3")
    private final String dayOfMonth;
    @SerializedName("4")
    private final int attendanceTaken;
    @SerializedName("5")
    private final String attendanceTimeStart;
    @SerializedName("6")
    private final String attendanceTimeEnd;
    @SerializedName("7")
    private final int attendanceTotal;
    @SerializedName("8")
    private final int attendancePresent;
    @SerializedName("9")
    private final int attendanceAbsent;
    @SerializedName("a")
    private final int isToday;
    @SerializedName("b")
    private final int attendanceState;
    @SerializedName("c")
    private final String lateBy;

    public AttendanceMyEmployeeDailyModel(String attendanceTitle, String dayOfMonth, int attendanceTaken,
                                          String attendanceTimeStart, String attendanceTimeEnd,
                                          int attendanceTotal, int attendancePresent,
                                          int attendanceAbsent, int isToday, int attendanceState,
                                          String lateBy) {
        this.attendanceTitle = attendanceTitle;
        this.dayOfMonth = dayOfMonth;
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

    public String getDayOfMonth() {
        return dayOfMonth;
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

    public int getAttendanceState() {
        return attendanceState;
    }

    public String getLateBy() {
        return lateBy;
    }
}
