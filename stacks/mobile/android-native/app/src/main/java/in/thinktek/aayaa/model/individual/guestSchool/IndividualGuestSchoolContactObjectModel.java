package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolContactObjectModel {
    @SerializedName("individual_guest_contact")
    private final IndividualGuestSchoolContactModel individualGuestSchoolContactModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolContactObjectModel(IndividualGuestSchoolContactModel individualGuestSchoolContactModel, String errorMessage, boolean error) {
        this.individualGuestSchoolContactModel = individualGuestSchoolContactModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolContactModel getIndividualGuestSchoolContactModel() {
        return individualGuestSchoolContactModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
