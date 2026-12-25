package in.thinktek.aayaa.model.lists.attendance.employee.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyEmployeeMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceMyEmployeeObjectModel attendanceMyEmployeeObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceMyEmployeeMainObjectModel(AttendanceMyEmployeeObjectModel attendanceMyEmployeeObjectModel, String errorMessage, boolean error) {
        this.attendanceMyEmployeeObjectModel = attendanceMyEmployeeObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceMyEmployeeObjectModel getAttendanceMyEmployeeObjectModel() {
        return attendanceMyEmployeeObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
