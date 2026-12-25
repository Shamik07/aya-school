package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolHomeObjectModel {
    @SerializedName("individual_guest_school_home")
    private final IndividualGuestSchoolHomeModel individualGuestSchoolHomeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolHomeObjectModel(IndividualGuestSchoolHomeModel individualGuestSchoolHomeModel, String errorMessage, boolean error) {
        this.individualGuestSchoolHomeModel = individualGuestSchoolHomeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolHomeModel getIndividualGuestSchoolHomeModel() {
        return individualGuestSchoolHomeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
