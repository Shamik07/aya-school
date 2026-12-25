package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceHourlyEmployeeListObjectModel {
    @SerializedName("hourly_attendance")
    private final List<AttendanceHourlyEmployeeListModel> listOfAttendanceHourlyEmployeeListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceHourlyEmployeeListObjectModel(List<AttendanceHourlyEmployeeListModel> listOfAttendanceHourlyEmployeeListModel, String errorMessage, boolean error) {
        this.listOfAttendanceHourlyEmployeeListModel = listOfAttendanceHourlyEmployeeListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendanceHourlyEmployeeListModel> getListOfAttendanceHourlyEmployeeListModel() {
        return listOfAttendanceHourlyEmployeeListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
