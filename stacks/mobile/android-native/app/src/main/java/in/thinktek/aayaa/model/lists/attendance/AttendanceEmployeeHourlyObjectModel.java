package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEmployeeHourlyObjectModel {
    @SerializedName("hourly_attendance")
    private final List<AttendanceEmployeeHourlyModel> listOfAttendanceEmployeeHourlyModel;
    @SerializedName("holiday")
    private final HolidaySingleModel holidaySingleModel;

    public AttendanceEmployeeHourlyObjectModel(List<AttendanceEmployeeHourlyModel> listOfAttendanceEmployeeHourlyModel, HolidaySingleModel holidaySingleModel) {
        this.listOfAttendanceEmployeeHourlyModel = listOfAttendanceEmployeeHourlyModel;
        this.holidaySingleModel = holidaySingleModel;
    }

    public List<AttendanceEmployeeHourlyModel> getListOfAttendanceEmployeeHourlyModel() {
        return listOfAttendanceEmployeeHourlyModel;
    }

    public HolidaySingleModel getHolidaySingleModel() {
        return holidaySingleModel;
    }
}
