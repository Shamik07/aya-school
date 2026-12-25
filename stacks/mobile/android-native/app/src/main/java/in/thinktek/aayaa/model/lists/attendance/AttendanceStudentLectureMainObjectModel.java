package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentLectureMainObjectModel {
    @SerializedName("attendance")
    private final AttendanceStudentLectureObjectModel attendanceStudentLectureObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceStudentLectureMainObjectModel(AttendanceStudentLectureObjectModel attendanceStudentLectureObjectModel, String errorMessage, boolean error) {
        this.attendanceStudentLectureObjectModel = attendanceStudentLectureObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceStudentLectureObjectModel getAttendanceStudentLectureObjectModel() {
        return attendanceStudentLectureObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
