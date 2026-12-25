package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGifObjectModel {
    @SerializedName("individual_gif")
    private final IndividualGifModel individualGifModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGifObjectModel(IndividualGifModel individualGifModel, String errorMessage, boolean error) {
        this.individualGifModel = individualGifModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGifModel getIndividualGifModel() {
        return individualGifModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
