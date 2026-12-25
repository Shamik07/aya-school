package in.thinktek.aayaa.model.lists.examSection.list.examMain;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultMainExamStudentsListMainObjectModel {
    @SerializedName("results")
    private final ResultMainExamStudentsListObjectModel resultMainExamStudentsListObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResultMainExamStudentsListMainObjectModel(ResultMainExamStudentsListObjectModel resultMainExamStudentsListObjectModel, String errorMessage, boolean error) {
        this.resultMainExamStudentsListObjectModel = resultMainExamStudentsListObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResultMainExamStudentsListObjectModel getResultMainExamStudentsListObjectModel() {
        return resultMainExamStudentsListObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
