package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualFeedbackChatObjectModel {
    @SerializedName("individual_feedback_chat")
    private final IndividualFeedbackChatModel individualFeedbackChatModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualFeedbackChatObjectModel(IndividualFeedbackChatModel individualFeedbackChatModel, String errorMessage, boolean error) {
        this.individualFeedbackChatModel = individualFeedbackChatModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualFeedbackChatModel getIndividualFeedbackChatModel() {
        return individualFeedbackChatModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
