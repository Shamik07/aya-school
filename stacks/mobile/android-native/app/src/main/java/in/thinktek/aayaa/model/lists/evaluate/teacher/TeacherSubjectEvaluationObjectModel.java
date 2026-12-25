package in.thinktek.aayaa.model.lists.evaluate.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherSubjectEvaluationObjectModel {

    @SerializedName("evaluation")
    private final List<TeacherSubjectEvaluationModel> listOfTeacherSubjectEvaluationModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TeacherSubjectEvaluationObjectModel(List<TeacherSubjectEvaluationModel> listOfTeacherSubjectEvaluationModel, String errorMessage, boolean error) {
        this.listOfTeacherSubjectEvaluationModel = listOfTeacherSubjectEvaluationModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TeacherSubjectEvaluationModel> getListOfTeacherSubjectEvaluationModel() {
        return listOfTeacherSubjectEvaluationModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
