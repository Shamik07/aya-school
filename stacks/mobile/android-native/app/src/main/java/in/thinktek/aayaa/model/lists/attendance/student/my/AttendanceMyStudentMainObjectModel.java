package in.thinktek.aayaa.model.lists.attendance.student.my;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyStudentMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceMyStudentObjectModel attendanceMyStudentObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceMyStudentMainObjectModel(AttendanceMyStudentObjectModel attendanceMyStudentObjectModel, String errorMessage, boolean error) {
        this.attendanceMyStudentObjectModel = attendanceMyStudentObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceMyStudentObjectModel getAttendanceMyStudentObjectModel() {
        return attendanceMyStudentObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
