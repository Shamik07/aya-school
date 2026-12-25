package in.thinktek.aayaa.model.individual.fee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualFeePlanObjectModel {
    @SerializedName("individual_fee_plan")
    private final IndividualFeePlanModel individualFeePlanModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualFeePlanObjectModel(IndividualFeePlanModel individualFeePlanModel, String errorMessage, boolean error) {
        this.individualFeePlanModel = individualFeePlanModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualFeePlanModel getIndividualFeePlanModel() {
        return individualFeePlanModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
