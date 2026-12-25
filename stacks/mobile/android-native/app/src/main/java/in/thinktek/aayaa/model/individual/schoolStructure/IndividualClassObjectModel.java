package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualClassObjectModel {
    @SerializedName("individual_class")
    private final IndividualClassModel individualClassModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualClassObjectModel(IndividualClassModel individualClassModel, String errorMessage, boolean error) {
        this.individualClassModel = individualClassModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualClassModel getIndividualClassModel() {
        return individualClassModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
