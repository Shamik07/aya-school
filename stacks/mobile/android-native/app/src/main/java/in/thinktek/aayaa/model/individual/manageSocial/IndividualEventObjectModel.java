package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualEventObjectModel {
    @SerializedName("individual_event")
    private final IndividualEventModel individualEventModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualEventObjectModel(IndividualEventModel individualEventModel, String errorMessage, boolean error) {
        this.individualEventModel = individualEventModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualEventModel getIndividualEventModel() {
        return individualEventModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
