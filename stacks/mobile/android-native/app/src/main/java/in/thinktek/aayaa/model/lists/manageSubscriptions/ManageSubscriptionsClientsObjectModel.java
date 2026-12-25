package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSubscriptionsClientsObjectModel {
    @SerializedName("manage_subscriptions_clients")
    private final List<ManageSubscriptionsClientsModel> listOfManageSubscriptionsClientsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageSubscriptionsClientsObjectModel(List<ManageSubscriptionsClientsModel> listOfManageSubscriptionsClientsModel, String errorMessage, boolean error) {
        this.listOfManageSubscriptionsClientsModel = listOfManageSubscriptionsClientsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageSubscriptionsClientsModel> getListOfManageSubscriptionsClientsModel() {
        return listOfManageSubscriptionsClientsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
