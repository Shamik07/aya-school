package in.thinktek.aayaa.model.lists.evaluate.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherFeedbackEvaluationObjectModel {

    @SerializedName("evaluate_feedback")
    private final List<TeacherFeedbackEvaluationModel> listOfTeacherFeedbackEvaluationModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TeacherFeedbackEvaluationObjectModel(List<TeacherFeedbackEvaluationModel> listOfTeacherFeedbackEvaluationModel, String errorMessage, boolean error) {
        this.listOfTeacherFeedbackEvaluationModel = listOfTeacherFeedbackEvaluationModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TeacherFeedbackEvaluationModel> getListOfTeacherFeedbackEvaluationModel() {
        return listOfTeacherFeedbackEvaluationModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
