package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualJobProfileObjectModel {
    @SerializedName("individual_job_profile")
    private final IndividualJobProfileModel individualJobProfileModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualJobProfileObjectModel(IndividualJobProfileModel individualJobProfileModel, String errorMessage, boolean error) {
        this.individualJobProfileModel = individualJobProfileModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualJobProfileModel getIndividualJobProfileModel() {
        return individualJobProfileModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
