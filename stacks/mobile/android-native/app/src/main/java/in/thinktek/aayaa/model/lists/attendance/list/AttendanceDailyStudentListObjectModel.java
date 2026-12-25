package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDailyStudentListObjectModel {
    @SerializedName("students_daily_attendance")
    private final List<AttendanceDailyStudentListModel> listOfAttendanceDailyStudentListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceDailyStudentListObjectModel(List<AttendanceDailyStudentListModel> listOfAttendanceDailyStudentListModel, String errorMessage, boolean error) {
        this.listOfAttendanceDailyStudentListModel = listOfAttendanceDailyStudentListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendanceDailyStudentListModel> getListOfAttendanceDailyStudentListModel() {
        return listOfAttendanceDailyStudentListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
