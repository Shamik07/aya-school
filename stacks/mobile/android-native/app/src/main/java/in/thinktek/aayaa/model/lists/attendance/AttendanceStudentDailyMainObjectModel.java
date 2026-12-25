package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentDailyMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceStudentDailyObjectModel attendanceStudentDailyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceStudentDailyMainObjectModel(AttendanceStudentDailyObjectModel attendanceStudentDailyObjectModel, String errorMessage, boolean error) {
        this.attendanceStudentDailyObjectModel = attendanceStudentDailyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceStudentDailyObjectModel getAttendanceStudentDailyObjectModel() {
        return attendanceStudentDailyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
