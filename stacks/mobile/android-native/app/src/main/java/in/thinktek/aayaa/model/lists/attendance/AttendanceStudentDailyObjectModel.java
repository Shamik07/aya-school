package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentDailyObjectModel {
    @SerializedName("daily_attendance")
    private final List<AttendanceStudentDailyModel> listOfAttendanceStudentDailyModel;
    @SerializedName("holiday")
    private final HolidaySingleModel holidaySingleModel;

    public AttendanceStudentDailyObjectModel(List<AttendanceStudentDailyModel> listOfAttendanceStudentDailyModel, HolidaySingleModel holidaySingleModel) {
        this.listOfAttendanceStudentDailyModel = listOfAttendanceStudentDailyModel;
        this.holidaySingleModel = holidaySingleModel;
    }

    public List<AttendanceStudentDailyModel> getListOfAttendanceStudentDailyModel() {
        return listOfAttendanceStudentDailyModel;
    }

    public HolidaySingleModel getHolidaySingleModel() {
        return holidaySingleModel;
    }
}
