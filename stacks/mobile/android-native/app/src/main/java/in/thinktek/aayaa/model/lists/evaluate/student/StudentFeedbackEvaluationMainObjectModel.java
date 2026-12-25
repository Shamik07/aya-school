package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentFeedbackEvaluationMainObjectModel {

    @SerializedName("evaluate_feedback")
    private final StudentFeedbackEvaluationObjectModel studentFeedbackEvaluationObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public StudentFeedbackEvaluationMainObjectModel(StudentFeedbackEvaluationObjectModel studentFeedbackEvaluationObjectModel, String errorMessage, boolean error) {
        this.studentFeedbackEvaluationObjectModel = studentFeedbackEvaluationObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public StudentFeedbackEvaluationObjectModel getStudentFeedbackEvaluationObjectModel() {
        return studentFeedbackEvaluationObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
