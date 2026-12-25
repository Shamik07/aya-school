package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEmployeeHourlyMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceEmployeeHourlyObjectModel attendanceEmployeeHourlyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceEmployeeHourlyMainObjectModel(AttendanceEmployeeHourlyObjectModel attendanceEmployeeHourlyObjectModel, String errorMessage, boolean error) {
        this.attendanceEmployeeHourlyObjectModel = attendanceEmployeeHourlyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceEmployeeHourlyObjectModel getAttendanceEmployeeHourlyObjectModel() {
        return attendanceEmployeeHourlyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
