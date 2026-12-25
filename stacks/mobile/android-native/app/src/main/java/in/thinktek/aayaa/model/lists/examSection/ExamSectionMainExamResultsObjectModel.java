package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamResultsObjectModel {
    @SerializedName("results")
    private final List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamSectionMainExamResultsObjectModel(List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel, String errorMessage, boolean error) {
        this.listOfExamSectionMainExamResultsModel = listOfExamSectionMainExamResultsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamSectionMainExamResultsModel> getListOfExamSectionMainExamResultsModel() {
        return listOfExamSectionMainExamResultsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
