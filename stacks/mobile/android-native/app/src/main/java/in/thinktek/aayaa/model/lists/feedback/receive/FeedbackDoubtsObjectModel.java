package in.thinktek.aayaa.model.lists.feedback.receive;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackDoubtsObjectModel {
    @SerializedName("doubts")
    private final List<FeedbackDoubtsModel> listOfFeedbackDoubtsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeedbackDoubtsObjectModel(List<FeedbackDoubtsModel> listOfFeedbackDoubtsModel, String errorMessage, boolean error) {
        this.listOfFeedbackDoubtsModel = listOfFeedbackDoubtsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeedbackDoubtsModel> getListOfFeedbackDoubtsModel() {
        return listOfFeedbackDoubtsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
