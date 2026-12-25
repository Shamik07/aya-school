package in.thinktek.aayaa.model.individual.request;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualRequestObjectModel {
    @SerializedName("individual_request")
    private final IndividualRequestModel individualRequestModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualRequestObjectModel(IndividualRequestModel individualRequestModel, String errorMessage, boolean error) {
        this.individualRequestModel = individualRequestModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualRequestModel getIndividualRequestModel() {
        return individualRequestModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
