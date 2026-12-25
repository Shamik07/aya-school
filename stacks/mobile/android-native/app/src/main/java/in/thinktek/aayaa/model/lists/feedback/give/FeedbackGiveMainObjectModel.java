package in.thinktek.aayaa.model.lists.feedback.give;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackGiveMainObjectModel {
    @SerializedName("result")
    private final FeedbackGiveObjectModel feedbackGiveObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeedbackGiveMainObjectModel(FeedbackGiveObjectModel feedbackGiveObjectModel, String errorMessage, boolean error) {
        this.feedbackGiveObjectModel = feedbackGiveObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public FeedbackGiveObjectModel getFeedbackGiveObjectModel() {
        return feedbackGiveObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
