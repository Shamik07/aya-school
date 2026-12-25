package in.thinktek.aayaa.model.individual.manageSubscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSubscriptionClientObjectModel {
    @SerializedName("individual_subscription_client")
    private final IndividualSubscriptionClientModel individualSubscriptionClientModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSubscriptionClientObjectModel(IndividualSubscriptionClientModel individualSubscriptionClientModel, String errorMessage, boolean error) {
        this.individualSubscriptionClientModel = individualSubscriptionClientModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSubscriptionClientModel getIndividualSubscriptionClientModel() {
        return individualSubscriptionClientModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
