package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultsStudentObjectModel {
    @SerializedName("results")
    private final List<ResultsStudentModel> listOfResultsStudentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResultsStudentObjectModel(List<ResultsStudentModel> listOfResultsStudentModel, String errorMessage, boolean error) {
        this.listOfResultsStudentModel = listOfResultsStudentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ResultsStudentModel> getListOfResultsStudentModel() {
        return listOfResultsStudentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
