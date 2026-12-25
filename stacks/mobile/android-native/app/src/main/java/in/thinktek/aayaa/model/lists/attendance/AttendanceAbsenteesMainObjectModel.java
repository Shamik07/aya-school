package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceAbsenteesMainObjectModel {
    @SerializedName("absentees")
    private final AttendanceAbsenteesObjectModel attendanceAbsenteesObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceAbsenteesMainObjectModel(AttendanceAbsenteesObjectModel attendanceAbsenteesObjectModel, String errorMessage, boolean error) {
        this.attendanceAbsenteesObjectModel = attendanceAbsenteesObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AttendanceAbsenteesObjectModel getAttendanceAbsenteesObjectModel() {
        return attendanceAbsenteesObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
