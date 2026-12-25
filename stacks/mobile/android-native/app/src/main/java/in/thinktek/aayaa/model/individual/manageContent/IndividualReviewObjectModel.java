package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualReviewObjectModel {
    @SerializedName("individual_review")
    private final IndividualReviewModel individualReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualReviewObjectModel(IndividualReviewModel individualReviewModel, String errorMessage, boolean error) {
        this.individualReviewModel = individualReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualReviewModel getIndividualReviewModel() {
        return individualReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
