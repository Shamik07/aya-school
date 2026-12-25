package in.thinktek.aayaa.model.lists.feedback.doubts;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackDoubtsListMainObjectModel {
    @SerializedName("receive_doubts_feedback")
    private final FeedbackDoubtsListObjectModel feedbackDoubtsListObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeedbackDoubtsListMainObjectModel(FeedbackDoubtsListObjectModel feedbackDoubtsListObjectModel, String errorMessage, boolean error) {
        this.feedbackDoubtsListObjectModel = feedbackDoubtsListObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public FeedbackDoubtsListObjectModel getFeedbackDoubtsListObjectModel() {
        return feedbackDoubtsListObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
