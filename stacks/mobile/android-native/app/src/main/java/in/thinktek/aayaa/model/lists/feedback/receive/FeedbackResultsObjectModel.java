package in.thinktek.aayaa.model.lists.feedback.receive;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackResultsObjectModel {
    @SerializedName("result")
    private final List<FeedbackResultsModel> listOfFeedbackResultsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeedbackResultsObjectModel(List<FeedbackResultsModel> listOfFeedbackResultsModel, String errorMessage, boolean error) {
        this.listOfFeedbackResultsModel = listOfFeedbackResultsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeedbackResultsModel> getListOfFeedbackResultsModel() {
        return listOfFeedbackResultsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
