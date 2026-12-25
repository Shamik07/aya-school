package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeResultListOfStudentsMainObjectModel {
    @SerializedName("students")
    private final ExamPracticeResultListOfStudentsObjectModel examPracticeResultListOfStudentsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamPracticeResultListOfStudentsMainObjectModel(ExamPracticeResultListOfStudentsObjectModel examPracticeResultListOfStudentsObjectModel, String errorMessage, boolean error) {
        this.examPracticeResultListOfStudentsObjectModel = examPracticeResultListOfStudentsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ExamPracticeResultListOfStudentsObjectModel getExamPracticeResultListOfStudentsObjectModel() {
        return examPracticeResultListOfStudentsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
