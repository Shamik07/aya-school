package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendancePeriodStudentListObjectModel {
    @SerializedName("period_attendance")
    private final List<AttendancePeriodStudentListModel> listOfAttendancePeriodStudentListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendancePeriodStudentListObjectModel(List<AttendancePeriodStudentListModel> listOfAttendancePeriodStudentListModel, String errorMessage, boolean error) {
        this.listOfAttendancePeriodStudentListModel = listOfAttendancePeriodStudentListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendancePeriodStudentListModel> getListOfAttendancePeriodStudentListModel() {
        return listOfAttendancePeriodStudentListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
