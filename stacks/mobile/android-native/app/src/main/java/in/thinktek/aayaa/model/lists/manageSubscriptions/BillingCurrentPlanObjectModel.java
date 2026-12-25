package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class BillingCurrentPlanObjectModel {
    @SerializedName("bills")
    private final List<BillingCurrentPlanModel> billingCurrentPlanModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public BillingCurrentPlanObjectModel(List<BillingCurrentPlanModel> billingCurrentPlanModel,
                                         String errorMessage, boolean error) {
        this.billingCurrentPlanModel = billingCurrentPlanModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<BillingCurrentPlanModel> getBillingCurrentPlanModel() {
        return billingCurrentPlanModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
