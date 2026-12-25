package in.thinktek.aayaa.model.lists.schoolUsers.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentSubjectsObjectModel {
    @SerializedName("student_subjects")
    private final List<StudentSubjectsModel> listOfStudentSubjectsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public StudentSubjectsObjectModel(List<StudentSubjectsModel> listOfStudentSubjectsModel, String errorMessage, boolean error) {
        this.listOfStudentSubjectsModel = listOfStudentSubjectsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<StudentSubjectsModel> getListOfStudentSubjectsModel() {
        return listOfStudentSubjectsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
