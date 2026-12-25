package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherSubjectsObjectModel {
    @SerializedName("teacher_subjects")
    private final List<TeacherSubjectsModel> listOfTeacherSubjectsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TeacherSubjectsObjectModel(List<TeacherSubjectsModel> listOfTeacherSubjectsModel, String errorMessage, boolean error) {
        this.listOfTeacherSubjectsModel = listOfTeacherSubjectsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TeacherSubjectsModel> getListOfTeacherSubjectsModel() {
        return listOfTeacherSubjectsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
