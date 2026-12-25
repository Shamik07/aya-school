package in.thinktek.aayaa.model.lists.attendance.student.evaluate;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateStudentObjectModel {
    @SerializedName("1")
    private final List<AttendanceEvaluateStudentOverallModel> listOfAttendanceEvaluateStudentOverallModel;
    @SerializedName("2")
    private final List<AttendanceEvaluateStudentSubjectTeacherModel> listOfAttendanceEvaluateStudentSubjectTeacherModel;

    public AttendanceEvaluateStudentObjectModel(List<AttendanceEvaluateStudentOverallModel> listOfAttendanceEvaluateStudentOverallModel,
                                                List<AttendanceEvaluateStudentSubjectTeacherModel> listOfAttendanceEvaluateStudentSubjectTeacherModel) {
        this.listOfAttendanceEvaluateStudentOverallModel = listOfAttendanceEvaluateStudentOverallModel;
        this.listOfAttendanceEvaluateStudentSubjectTeacherModel = listOfAttendanceEvaluateStudentSubjectTeacherModel;
    }

    public List<AttendanceEvaluateStudentOverallModel> getListOfAttendanceEvaluateStudentOverallModel() {
        return listOfAttendanceEvaluateStudentOverallModel;
    }

    public List<AttendanceEvaluateStudentSubjectTeacherModel> getListOfAttendanceEvaluateStudentSubjectTeacherModel() {
        return listOfAttendanceEvaluateStudentSubjectTeacherModel;
    }
}
