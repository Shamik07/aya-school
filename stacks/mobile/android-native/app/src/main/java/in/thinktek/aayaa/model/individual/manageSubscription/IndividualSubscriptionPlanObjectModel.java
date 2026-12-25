package in.thinktek.aayaa.model.individual.manageSubscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSubscriptionPlanObjectModel {
    @SerializedName("individual_subscription_plan")
    private final IndividualSubscriptionPlanModel individualSubscriptionPlanModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSubscriptionPlanObjectModel(IndividualSubscriptionPlanModel individualSubscriptionPlanModel, String errorMessage, boolean error) {
        this.individualSubscriptionPlanModel = individualSubscriptionPlanModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSubscriptionPlanModel getIndividualSubscriptionPlanModel() {
        return individualSubscriptionPlanModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
