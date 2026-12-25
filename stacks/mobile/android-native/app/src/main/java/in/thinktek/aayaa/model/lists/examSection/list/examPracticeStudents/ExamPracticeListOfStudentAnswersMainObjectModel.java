package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeListOfStudentAnswersMainObjectModel {
    @SerializedName("images")
    private final ExamPracticeListOfStudentAnswersObjectModel examPracticeListOfStudentAnswersObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamPracticeListOfStudentAnswersMainObjectModel(ExamPracticeListOfStudentAnswersObjectModel examPracticeListOfStudentAnswersObjectModel,
                                                           String errorMessage, boolean error) {
        this.examPracticeListOfStudentAnswersObjectModel = examPracticeListOfStudentAnswersObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ExamPracticeListOfStudentAnswersObjectModel getExamPracticeListOfStudentAnswersObjectModel() {
        return examPracticeListOfStudentAnswersObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
