package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSessionObjectModel {
    @SerializedName("individual_session")
    private final IndividualSessionModel individualSessionModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSessionObjectModel(IndividualSessionModel individualSessionModel, String errorMessage, boolean error) {
        this.individualSessionModel = individualSessionModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSessionModel getIndividualSessionModel() {
        return individualSessionModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
