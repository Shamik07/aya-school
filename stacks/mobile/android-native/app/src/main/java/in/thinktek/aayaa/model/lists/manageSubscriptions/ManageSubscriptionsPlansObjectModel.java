package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSubscriptionsPlansObjectModel {
    @SerializedName("manage_subscriptions_plans")
    private final List<ManageSubscriptionsPlansModel> listOfManageSubscriptionsPlansModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageSubscriptionsPlansObjectModel(List<ManageSubscriptionsPlansModel> listOfManageSubscriptionsPlansModel,
                                               String errorMessage, boolean error) {
        this.listOfManageSubscriptionsPlansModel = listOfManageSubscriptionsPlansModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageSubscriptionsPlansModel> getListOfManageSubscriptionsPlansModel() {
        return listOfManageSubscriptionsPlansModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
