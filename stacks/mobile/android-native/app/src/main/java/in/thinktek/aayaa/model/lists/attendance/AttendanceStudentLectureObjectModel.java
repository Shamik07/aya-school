package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentLectureObjectModel {
    @SerializedName("lecture_attendance")
    private final List<AttendanceStudentLectureModel> listOfAttendanceStudentLectureModel;
    @SerializedName("holiday")
    private final HolidaySingleModel holidaySingleModel;

    public AttendanceStudentLectureObjectModel(List<AttendanceStudentLectureModel> listOfAttendanceStudentLectureModel, HolidaySingleModel holidaySingleModel) {
        this.listOfAttendanceStudentLectureModel = listOfAttendanceStudentLectureModel;
        this.holidaySingleModel = holidaySingleModel;
    }

    public List<AttendanceStudentLectureModel> getListOfAttendanceStudentLectureModel() {
        return listOfAttendanceStudentLectureModel;
    }

    public HolidaySingleModel getHolidaySingleModel() {
        return holidaySingleModel;
    }
}
