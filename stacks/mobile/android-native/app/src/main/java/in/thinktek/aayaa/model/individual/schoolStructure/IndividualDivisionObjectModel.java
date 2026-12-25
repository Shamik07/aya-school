package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualDivisionObjectModel {
    @SerializedName("individual_division")
    private final IndividualDivisionModel individualDivisionModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualDivisionObjectModel(IndividualDivisionModel individualDivisionModel, String errorMessage, boolean error) {
        this.individualDivisionModel = individualDivisionModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualDivisionModel getIndividualDivisionModel() {
        return individualDivisionModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
