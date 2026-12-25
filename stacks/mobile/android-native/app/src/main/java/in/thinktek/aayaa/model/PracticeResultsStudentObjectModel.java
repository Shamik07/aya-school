package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.lists.examSection.ResultsStudentModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class PracticeResultsStudentObjectModel {
    @SerializedName("recent_practice_results")
    private final List<ResultsStudentModel> recentResultsPracticeStudentModel;
    @SerializedName("pending_practice_results")
    private final List<ResultsStudentModel> pendingResultsPracticeStudentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public PracticeResultsStudentObjectModel(List<ResultsStudentModel> recentResultsPracticeStudentModel,
                                             List<ResultsStudentModel> pendingResultsPracticeStudentModel,
                                             String errorMessage, boolean error) {
        this.recentResultsPracticeStudentModel = recentResultsPracticeStudentModel;
        this.pendingResultsPracticeStudentModel = pendingResultsPracticeStudentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ResultsStudentModel> getRecentResultsPracticeStudentModel() {
        return recentResultsPracticeStudentModel;
    }

    public List<ResultsStudentModel> getPendingResultsPracticeStudentModel() {
        return pendingResultsPracticeStudentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
