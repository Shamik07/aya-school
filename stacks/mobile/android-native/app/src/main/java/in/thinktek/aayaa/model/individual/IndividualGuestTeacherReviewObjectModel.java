package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestTeacherReviewObjectModel {
    @SerializedName("individual_review")
    private final IndividualGuestTeacherReviewModel individualGuestTeacherReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestTeacherReviewObjectModel(IndividualGuestTeacherReviewModel individualGuestTeacherReviewModel, String errorMessage, boolean error) {
        this.individualGuestTeacherReviewModel = individualGuestTeacherReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestTeacherReviewModel getIndividualGuestTeacherReviewModel() {
        return individualGuestTeacherReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
