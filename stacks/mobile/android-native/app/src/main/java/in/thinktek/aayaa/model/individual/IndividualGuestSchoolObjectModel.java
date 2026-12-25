package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolObjectModel {
    @SerializedName("individual_guest_school")
    private final IndividualGuestSchoolModel individualGuestSchoolModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolObjectModel(IndividualGuestSchoolModel individualGuestSchoolModel, String errorMessage, boolean error) {
        this.individualGuestSchoolModel = individualGuestSchoolModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolModel getIndividualGuestSchoolModel() {
        return individualGuestSchoolModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
