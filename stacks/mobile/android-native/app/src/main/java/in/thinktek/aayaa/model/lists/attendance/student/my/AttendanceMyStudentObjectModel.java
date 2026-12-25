package in.thinktek.aayaa.model.lists.attendance.student.my;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceMyStudentObjectModel {
    @SerializedName("1")
    private final int hasLectureAttendance;
    @SerializedName("2")
    private final List<AttendanceMyStudentLectureModel> listOfAttendanceMyStudentLectureModel;
    @SerializedName("3")
    private final List<AttendanceMyStudentDailyModel> listOfAttendanceMyStudentDailyModel;
    @SerializedName("4")
    private final List<AttendanceMyStudentLectureHeadersModel> listOfAttendanceMyStudentLectureHeadersModel;

    public AttendanceMyStudentObjectModel(int hasLectureAttendance,
                                          List<AttendanceMyStudentLectureModel> listOfAttendanceMyStudentLectureModel,
                                          List<AttendanceMyStudentDailyModel> listOfAttendanceMyStudentDailyModel,
                                          List<AttendanceMyStudentLectureHeadersModel> listOfAttendanceMyStudentLectureHeadersModel) {
        this.hasLectureAttendance = hasLectureAttendance;
        this.listOfAttendanceMyStudentLectureModel = listOfAttendanceMyStudentLectureModel;
        this.listOfAttendanceMyStudentDailyModel = listOfAttendanceMyStudentDailyModel;
        this.listOfAttendanceMyStudentLectureHeadersModel = listOfAttendanceMyStudentLectureHeadersModel;
    }

    public int getHasLectureAttendance() {
        return hasLectureAttendance;
    }

    public List<AttendanceMyStudentLectureModel> getListOfAttendanceMyStudentLectureModel() {
        return listOfAttendanceMyStudentLectureModel;
    }

    public List<AttendanceMyStudentDailyModel> getListOfAttendanceMyStudentDailyModel() {
        return listOfAttendanceMyStudentDailyModel;
    }

    public List<AttendanceMyStudentLectureHeadersModel> getListOfAttendanceMyStudentLectureHeadersModel() {
        return listOfAttendanceMyStudentLectureHeadersModel;
    }
}
