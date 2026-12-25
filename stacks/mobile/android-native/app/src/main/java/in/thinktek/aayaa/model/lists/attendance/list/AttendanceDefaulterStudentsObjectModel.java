package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDefaulterStudentsObjectModel {
    @SerializedName("defaulters")
    private final List<AttendanceDefaulterStudentsModel> listOfAttendanceDefaulterStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AttendanceDefaulterStudentsObjectModel(List<AttendanceDefaulterStudentsModel> listOfAttendanceDefaulterStudentsModel,
                                                  String errorMessage, boolean error) {
        this.listOfAttendanceDefaulterStudentsModel = listOfAttendanceDefaulterStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AttendanceDefaulterStudentsModel> getListOfAttendanceDefaulterStudentsModel() {
        return listOfAttendanceDefaulterStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
