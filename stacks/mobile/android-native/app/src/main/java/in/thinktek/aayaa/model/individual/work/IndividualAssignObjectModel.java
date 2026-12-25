package in.thinktek.aayaa.model.individual.work;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualAssignObjectModel {
    @SerializedName("individual_assign")
    private final IndividualAssignModel individualAssignModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualAssignObjectModel(IndividualAssignModel individualAssignModel, String errorMessage, boolean error) {
        this.individualAssignModel = individualAssignModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualAssignModel getIndividualAssignModel() {
        return individualAssignModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
