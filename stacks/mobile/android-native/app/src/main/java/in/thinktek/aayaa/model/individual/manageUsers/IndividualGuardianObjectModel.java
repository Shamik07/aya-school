package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuardianObjectModel {
    @SerializedName("individual_guardian")
    private final IndividualGuardianModel individualGuardianModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuardianObjectModel(IndividualGuardianModel individualGuardianModel, String errorMessage, boolean error) {
        this.individualGuardianModel = individualGuardianModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuardianModel getIndividualGuardianModel() {
        return individualGuardianModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
