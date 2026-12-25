package in.thinktek.aayaa.model.lists.attendance.student.evaluate;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateStudentMainObjectModel {
    @SerializedName("evaluate")
    private final AttendanceEvaluateStudentObjectModel attendanceEvaluateStudentObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceEvaluateStudentMainObjectModel(AttendanceEvaluateStudentObjectModel attendanceEvaluateStudentObjectModel,
                                                    String errorMessage, boolean error) {
        this.attendanceEvaluateStudentObjectModel = attendanceEvaluateStudentObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceEvaluateStudentObjectModel getAttendanceEvaluateStudentObjectModel() {
        return attendanceEvaluateStudentObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
