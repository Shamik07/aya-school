package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDefaultersListObjectModel {
    @SerializedName("defaulters")
    private final List<AttendanceDefaultersListModel> listOfAttendanceDefaultersListModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceDefaultersListObjectModel(List<AttendanceDefaultersListModel> listOfAttendanceDefaultersListModels,
                                               String errorMessage, boolean error) {
        this.listOfAttendanceDefaultersListModels = listOfAttendanceDefaultersListModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendanceDefaultersListModel> getListOfAttendanceDefaultersListModels() {
        return listOfAttendanceDefaultersListModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
