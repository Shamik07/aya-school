package in.thinktek.aayaa.model.lists.examSection.list.exam;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultExamStudentsListMainObjectModel {
    @SerializedName("results")
    private final ResultExamStudentsListObjectModel resultExamStudentsListObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResultExamStudentsListMainObjectModel(ResultExamStudentsListObjectModel resultExamStudentsListObjectModel, String errorMessage, boolean error) {
        this.resultExamStudentsListObjectModel = resultExamStudentsListObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResultExamStudentsListObjectModel getResultExamStudentsListObjectModel() {
        return resultExamStudentsListObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
