package in.thinktek.aayaa.model.lists.examSection.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamsStudentMainObjectModel {
    @SerializedName("exams")
    private final ExamsStudentObjectModel examsStudentObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamsStudentMainObjectModel(ExamsStudentObjectModel examsStudentObjectModel, String errorMessage, boolean error) {
        this.examsStudentObjectModel = examsStudentObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ExamsStudentObjectModel getExamsStudentObjectModel() {
        return examsStudentObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
