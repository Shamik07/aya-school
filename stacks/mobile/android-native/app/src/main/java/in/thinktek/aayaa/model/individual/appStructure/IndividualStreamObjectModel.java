package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualStreamObjectModel {
    @SerializedName("individual_stream")
    private final IndividualStreamModel individualStreamModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualStreamObjectModel(IndividualStreamModel individualStreamModel, String errorMessage, boolean error) {
        this.individualStreamModel = individualStreamModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualStreamModel getIndividualStreamModel() {
        return individualStreamModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
