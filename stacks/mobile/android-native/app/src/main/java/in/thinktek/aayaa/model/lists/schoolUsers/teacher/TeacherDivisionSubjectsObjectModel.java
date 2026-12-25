package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherDivisionSubjectsObjectModel {
    @SerializedName("teacher_division_subjects")
    private final List<TeacherDivisionSubjectsModel> listOfTeacherDivisionSubjectsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TeacherDivisionSubjectsObjectModel(List<TeacherDivisionSubjectsModel> listOfTeacherDivisionSubjectsModel, String errorMessage, boolean error) {
        this.listOfTeacherDivisionSubjectsModel = listOfTeacherDivisionSubjectsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TeacherDivisionSubjectsModel> getListOfTeacherDivisionSubjectsModel() {
        return listOfTeacherDivisionSubjectsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
