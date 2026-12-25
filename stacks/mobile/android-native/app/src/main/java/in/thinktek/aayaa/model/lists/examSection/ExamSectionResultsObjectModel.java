package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionResultsObjectModel {
    @SerializedName("results")
    private final List<ExamSectionResultsModel> listOfExamSectionResultsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamSectionResultsObjectModel(List<ExamSectionResultsModel> listOfExamSectionResultsModel, String errorMessage, boolean error) {
        this.listOfExamSectionResultsModel = listOfExamSectionResultsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamSectionResultsModel> getListOfExamSectionResultsModel() {
        return listOfExamSectionResultsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
