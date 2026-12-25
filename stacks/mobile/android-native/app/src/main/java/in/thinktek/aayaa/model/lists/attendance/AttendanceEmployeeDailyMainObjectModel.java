package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEmployeeDailyMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceEmployeeDailyObjectModel attendanceEmployeeDailyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceEmployeeDailyMainObjectModel(AttendanceEmployeeDailyObjectModel attendanceEmployeeDailyObjectModel, String errorMessage, boolean error) {
        this.attendanceEmployeeDailyObjectModel = attendanceEmployeeDailyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceEmployeeDailyObjectModel getAttendanceEmployeeDailyObjectModel() {
        return attendanceEmployeeDailyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
