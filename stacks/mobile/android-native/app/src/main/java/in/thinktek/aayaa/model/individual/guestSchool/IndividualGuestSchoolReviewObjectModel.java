package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolReviewObjectModel {
    @SerializedName("individual_review")
    private final IndividualGuestSchoolReviewModel individualGuestSchoolReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolReviewObjectModel(IndividualGuestSchoolReviewModel individualGuestSchoolReviewModel, String errorMessage, boolean error) {
        this.individualGuestSchoolReviewModel = individualGuestSchoolReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolReviewModel getIndividualGuestSchoolReviewModel() {
        return individualGuestSchoolReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
