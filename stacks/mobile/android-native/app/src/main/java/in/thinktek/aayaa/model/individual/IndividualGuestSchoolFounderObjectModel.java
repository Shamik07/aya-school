package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolFounderObjectModel {
    @SerializedName("individual_guest_school_founder")
    private final IndividualGuestSchoolFounderModel individualGuestSchoolFounderModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolFounderObjectModel(IndividualGuestSchoolFounderModel individualGuestSchoolFounderModel, String errorMessage, boolean error) {
        this.individualGuestSchoolFounderModel = individualGuestSchoolFounderModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolFounderModel getIndividualGuestSchoolFounderModel() {
        return individualGuestSchoolFounderModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
