package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentSubjectEvaluationObjectModel {

    @SerializedName("evaluation")
    private final List<StudentSubjectEvaluationModel> listOfStudentSubjectEvaluationModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public StudentSubjectEvaluationObjectModel(List<StudentSubjectEvaluationModel> listOfStudentSubjectEvaluationModel, String errorMessage, boolean error) {
        this.listOfStudentSubjectEvaluationModel = listOfStudentSubjectEvaluationModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<StudentSubjectEvaluationModel> getListOfStudentSubjectEvaluationModel() {
        return listOfStudentSubjectEvaluationModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
