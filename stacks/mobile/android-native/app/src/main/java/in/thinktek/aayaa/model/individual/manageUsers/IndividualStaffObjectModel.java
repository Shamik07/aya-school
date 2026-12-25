package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualStaffObjectModel {
    @SerializedName("individual_staff")
    private final IndividualStaffModel individualStaffModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualStaffObjectModel(IndividualStaffModel individualStaffModel, String errorMessage, boolean error) {
        this.individualStaffModel = individualStaffModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualStaffModel getIndividualStaffModel() {
        return individualStaffModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
