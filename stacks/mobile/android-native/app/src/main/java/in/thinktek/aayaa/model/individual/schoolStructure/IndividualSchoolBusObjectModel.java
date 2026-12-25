package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSchoolBusObjectModel {
    @SerializedName("individual_school_bus")
    private final IndividualSchoolBusModel individualSchoolBusModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSchoolBusObjectModel(IndividualSchoolBusModel individualSchoolBusModel, String errorMessage, boolean error) {
        this.individualSchoolBusModel = individualSchoolBusModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSchoolBusModel getIndividualSchoolBusModel() {
        return individualSchoolBusModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
