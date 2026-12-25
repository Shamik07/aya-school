package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualAppObjectModel {
    @SerializedName("individual_app")
    private final IndividualAppModel individualAppModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualAppObjectModel(IndividualAppModel individualAppModel, String errorMessage, boolean error) {
        this.individualAppModel = individualAppModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualAppModel getIndividualAppModel() {
        return individualAppModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
