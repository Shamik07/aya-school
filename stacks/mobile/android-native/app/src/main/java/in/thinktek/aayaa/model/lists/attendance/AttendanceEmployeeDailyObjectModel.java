package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEmployeeDailyObjectModel {
    @SerializedName("daily_attendance")
    private final List<AttendanceEmployeeDailyModel> listOfAttendanceEmployeeDailyModel;
    @SerializedName("holiday")
    private final HolidaySingleModel holidaySingleModel;

    public AttendanceEmployeeDailyObjectModel(List<AttendanceEmployeeDailyModel> listOfAttendanceEmployeeDailyModel, HolidaySingleModel holidaySingleModel) {
        this.listOfAttendanceEmployeeDailyModel = listOfAttendanceEmployeeDailyModel;
        this.holidaySingleModel = holidaySingleModel;
    }

    public List<AttendanceEmployeeDailyModel> getListOfAttendanceEmployeeDailyModel() {
        return listOfAttendanceEmployeeDailyModel;
    }

    public HolidaySingleModel getHolidaySingleModel() {
        return holidaySingleModel;
    }
}
