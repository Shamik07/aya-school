package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDailyEmployeeListObjectModel {
    @SerializedName("daily_attendance")
    private final List<AttendanceDailyEmployeeListModel> listOfAttendanceDailyEmployeeListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceDailyEmployeeListObjectModel(List<AttendanceDailyEmployeeListModel> listOfAttendanceDailyEmployeeListModel, String errorMessage, boolean error) {
        this.listOfAttendanceDailyEmployeeListModel = listOfAttendanceDailyEmployeeListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendanceDailyEmployeeListModel> getListOfAttendanceDailyEmployeeListModel() {
        return listOfAttendanceDailyEmployeeListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
