package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SubscriptionsBillsObjectModel {
    @SerializedName("bills")
    private final List<SubscriptionsBillsModel> subscriptionsBillsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SubscriptionsBillsObjectModel(List<SubscriptionsBillsModel> subscriptionsBillsModel,
                                         String errorMessage, boolean error) {
        this.subscriptionsBillsModel = subscriptionsBillsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SubscriptionsBillsModel> getSubscriptionsBillsModel() {
        return subscriptionsBillsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
