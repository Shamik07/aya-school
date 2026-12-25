package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LocateStudentListObjectModel {
    @SerializedName("locate_student_list_inside")
    private final List<LocateStudentListInsideModel> mLocateStudentListInsideModel;
    @SerializedName("locate_student_list_outside")
    private final List<LocateStudentListOutsideModel> mLocateStudentListOutsideModel;

    public LocateStudentListObjectModel(List<LocateStudentListInsideModel> locate_student_list_inside,List<LocateStudentListOutsideModel> locate_student_list_outside) {
        mLocateStudentListInsideModel = locate_student_list_inside;
        mLocateStudentListOutsideModel = locate_student_list_outside;
    }

    public List<LocateStudentListInsideModel> getLocateStudentListInsideModel() {
        return mLocateStudentListInsideModel;
    }

    public List<LocateStudentListOutsideModel> getLocateStudentListOutsideModel() {
        return mLocateStudentListOutsideModel;
    }
}
