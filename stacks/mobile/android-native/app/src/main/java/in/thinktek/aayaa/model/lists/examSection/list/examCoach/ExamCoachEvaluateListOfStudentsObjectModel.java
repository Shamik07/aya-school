package in.thinktek.aayaa.model.lists.examSection.list.examCoach;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamCoachEvaluateListOfStudentsObjectModel {
    @SerializedName("exam_coach_students")
    private final List<ExamCoachEvaluateListOfStudentsModel> listOfExamCoachEvaluateListOfStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamCoachEvaluateListOfStudentsObjectModel(List<ExamCoachEvaluateListOfStudentsModel> listOfExamCoachEvaluateListOfStudentsModel, String errorMessage, boolean error) {
        this.listOfExamCoachEvaluateListOfStudentsModel = listOfExamCoachEvaluateListOfStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamCoachEvaluateListOfStudentsModel> getListOfExamCoachEvaluateListOfStudentsModel() {
        return listOfExamCoachEvaluateListOfStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
