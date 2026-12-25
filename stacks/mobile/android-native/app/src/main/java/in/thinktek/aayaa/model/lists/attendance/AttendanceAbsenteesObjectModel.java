package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceAbsenteesObjectModel {
    @SerializedName("list_of_absentees")
    private final List<AttendanceAbsenteesListModel> listOfAttendanceAbsenteesListModel;
    @SerializedName("headers")
    private final List<AttendanceAbsenteesHeadersModel> listOfAttendanceAbsenteesHeadersModel;

    public AttendanceAbsenteesObjectModel(List<AttendanceAbsenteesListModel> listOfAttendanceAbsenteesListModel,
                                          List<AttendanceAbsenteesHeadersModel> listOfAttendanceAbsenteesHeadersModel) {
        this.listOfAttendanceAbsenteesListModel = listOfAttendanceAbsenteesListModel;
        this.listOfAttendanceAbsenteesHeadersModel = listOfAttendanceAbsenteesHeadersModel;
    }

    public List<AttendanceAbsenteesListModel> getListOfAttendanceAbsenteesListModel() {
        return listOfAttendanceAbsenteesListModel;
    }

    public List<AttendanceAbsenteesHeadersModel> getListOfAttendanceAbsenteesHeadersModel() {
        return listOfAttendanceAbsenteesHeadersModel;
    }
}
