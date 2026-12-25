package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualPrincipalObjectModel {
    @SerializedName("individual_principal")
    private final IndividualPrincipalModel individualPrincipalModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualPrincipalObjectModel(IndividualPrincipalModel individualPrincipalModel, String errorMessage, boolean error) {
        this.individualPrincipalModel = individualPrincipalModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualPrincipalModel getIndividualPrincipalModel() {
        return individualPrincipalModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
