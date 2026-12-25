package in.thinktek.aayaa.model.lists.attendance.employee.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyEmployeeHourlyHeadersModel {

    @SerializedName("1")
    private final String attendanceDate;
    @SerializedName("2")
    private final int dailyAttendanceState;

    public AttendanceMyEmployeeHourlyHeadersModel(String attendanceDate, int dailyAttendanceState) {
        this.attendanceDate = attendanceDate;
        this.dailyAttendanceState = dailyAttendanceState;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public int getDailyAttendanceState() {
        return dailyAttendanceState;
    }
}
