package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualAssignmentObjectModel {
    @SerializedName("individual_assignment")
    private final IndividualAssignmentModel individualAssignmentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualAssignmentObjectModel(IndividualAssignmentModel individualAssignmentModel, String errorMessage, boolean error) {
        this.individualAssignmentModel = individualAssignmentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualAssignmentModel getIndividualAssignmentModel() {
        return individualAssignmentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
