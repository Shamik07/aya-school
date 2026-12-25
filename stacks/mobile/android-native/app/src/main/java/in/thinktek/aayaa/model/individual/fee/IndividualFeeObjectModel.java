package in.thinktek.aayaa.model.individual.fee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualFeeObjectModel {
    @SerializedName("individual_fee")
    private final IndividualFeeModel individualFeeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualFeeObjectModel(IndividualFeeModel individualFeeModel, String errorMessage, boolean error) {
        this.individualFeeModel = individualFeeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualFeeModel getIndividualFeeModel() {
        return individualFeeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
