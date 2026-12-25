package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualContactObjectModel {
    @SerializedName("individual_contact")
    private final IndividualContactModel individualContactModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualContactObjectModel(IndividualContactModel individualContactModel, String errorMessage, boolean error) {
        this.individualContactModel = individualContactModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualContactModel getIndividualContactModel() {
        return individualContactModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
