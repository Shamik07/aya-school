package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualTrusteeObjectModel {
    @SerializedName("individual_trustee")
    private final IndividualTrusteeModel individualTrusteeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualTrusteeObjectModel(IndividualTrusteeModel individualTrusteeModel, String errorMessage, boolean error) {
        this.individualTrusteeModel = individualTrusteeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualTrusteeModel getIndividualTrusteeModel() {
        return individualTrusteeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
