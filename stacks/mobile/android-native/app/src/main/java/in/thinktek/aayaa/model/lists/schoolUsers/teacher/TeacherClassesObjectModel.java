package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherClassesObjectModel {
    @SerializedName("teacher_classes")
    private final List<TeacherClassesModel> listOfTeacherClassesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TeacherClassesObjectModel(List<TeacherClassesModel> listOfTeacherClassesModel, String errorMessage, boolean error) {
        this.listOfTeacherClassesModel = listOfTeacherClassesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TeacherClassesModel> getListOfTeacherClassesModel() {
        return listOfTeacherClassesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
