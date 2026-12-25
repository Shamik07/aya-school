package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSchoolAdminObjectModel {
    @SerializedName("individual_school_admin")
    private final IndividualSchoolAdminModel individualSchoolAdminModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSchoolAdminObjectModel(IndividualSchoolAdminModel individualSchoolAdminModel, String errorMessage, boolean error) {
        this.individualSchoolAdminModel = individualSchoolAdminModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSchoolAdminModel getIndividualSchoolAdminModel() {
        return individualSchoolAdminModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
