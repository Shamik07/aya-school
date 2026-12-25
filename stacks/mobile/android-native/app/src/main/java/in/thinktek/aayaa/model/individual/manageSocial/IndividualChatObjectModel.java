package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualChatObjectModel {
    @SerializedName("individual_chat")
    private final IndividualChatModel individualChatModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualChatObjectModel(IndividualChatModel individualChatModel, String errorMessage, boolean error) {
        this.individualChatModel = individualChatModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualChatModel getIndividualChatModel() {
        return individualChatModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
