package in.thinktek.aayaa.model.lists.attendance.employee.evaluate;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateEmployeeObjectModel {
    @SerializedName("evaluate")
    private final AttendanceEvaluateEmployeeModel attendanceEvaluateEmployeeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceEvaluateEmployeeObjectModel(AttendanceEvaluateEmployeeModel attendanceEvaluateEmployeeModel, String errorMessage, boolean error) {
        this.attendanceEvaluateEmployeeModel = attendanceEvaluateEmployeeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceEvaluateEmployeeModel getAttendanceEvaluateEmployeeModel() {
        return attendanceEvaluateEmployeeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
