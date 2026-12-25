package in.thinktek.aayaa.model.individual.work;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualPlanObjectModel {
    @SerializedName("individual_plan")
    private final IndividualPlanModel individualPlanModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualPlanObjectModel(IndividualPlanModel individualPlanModel, String errorMessage, boolean error) {
        this.individualPlanModel = individualPlanModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualPlanModel getIndividualPlanModel() {
        return individualPlanModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
