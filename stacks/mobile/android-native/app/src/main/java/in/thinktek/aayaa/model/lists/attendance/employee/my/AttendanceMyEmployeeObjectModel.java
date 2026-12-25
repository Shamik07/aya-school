package in.thinktek.aayaa.model.lists.attendance.employee.my;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyEmployeeObjectModel {
    @SerializedName("1")
    private final int hasHourlyAttendance;
    @SerializedName("2")
    private final List<AttendanceMyEmployeeHourlyModel> listOfAttendanceMyEmployeeHourlyModel;
    @SerializedName("3")
    private final List<AttendanceMyEmployeeDailyModel> listOfAttendanceMyEmployeeDailyModel;
    @SerializedName("4")
    private final List<AttendanceMyEmployeeHourlyHeadersModel> listOfAttendanceMyEmployeeHourlyHeadersModel;

    public AttendanceMyEmployeeObjectModel(int hasHourlyAttendance, List<AttendanceMyEmployeeHourlyModel> listOfAttendanceMyEmployeeHourlyModel,
                                           List<AttendanceMyEmployeeDailyModel> listOfAttendanceMyEmployeeDailyModel,
                                           List<AttendanceMyEmployeeHourlyHeadersModel> listOfAttendanceMyEmployeeHourlyHeadersModel) {
        this.hasHourlyAttendance = hasHourlyAttendance;
        this.listOfAttendanceMyEmployeeHourlyModel = listOfAttendanceMyEmployeeHourlyModel;
        this.listOfAttendanceMyEmployeeDailyModel = listOfAttendanceMyEmployeeDailyModel;
        this.listOfAttendanceMyEmployeeHourlyHeadersModel = listOfAttendanceMyEmployeeHourlyHeadersModel;
    }

    public int getHasHourlyAttendance() {
        return hasHourlyAttendance;
    }

    public List<AttendanceMyEmployeeHourlyModel> getListOfAttendanceMyEmployeeHourlyModel() {
        return listOfAttendanceMyEmployeeHourlyModel;
    }

    public List<AttendanceMyEmployeeDailyModel> getListOfAttendanceMyEmployeeDailyModel() {
        return listOfAttendanceMyEmployeeDailyModel;
    }

    public List<AttendanceMyEmployeeHourlyHeadersModel> getListOfAttendanceMyEmployeeHourlyHeadersModel() {
        return listOfAttendanceMyEmployeeHourlyHeadersModel;
    }
}
