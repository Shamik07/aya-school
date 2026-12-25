package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class ManageSubscriptionsPlansModel {
    @SerializedName("1")
    private final int subscriptionPlanId;
    @SerializedName("2")
    private final String subscriptionPlanTitle;
    @SerializedName("3")
    private final String subscriptionPlanAbb;
    @SerializedName("4")
    private final int subscriptionPlanHasImage;
    @SerializedName("5")
    private final String subscriptionPlanImageLink;
    @SerializedName("6")
    private final int numberOfDays;
    @SerializedName("7")
    private final double chargePerStudent;
    @SerializedName("8")
    private final String numberOfActiveClients;

    public ManageSubscriptionsPlansModel(int subscriptionPlanId, String subscriptionPlanTitle, String subscriptionPlanAbb,
                                         int subscriptionPlanHasImage, String subscriptionPlanImageLink, int numberOfDays,
                                         double chargePerStudent, String numberOfActiveClients) {
        this.subscriptionPlanId = subscriptionPlanId;
        this.subscriptionPlanTitle = subscriptionPlanTitle;
        this.subscriptionPlanAbb = subscriptionPlanAbb;
        this.subscriptionPlanHasImage = subscriptionPlanHasImage;
        this.subscriptionPlanImageLink = subscriptionPlanImageLink;
        this.numberOfDays = numberOfDays;
        this.chargePerStudent = chargePerStudent;
        this.numberOfActiveClients = numberOfActiveClients;
    }

    public int getSubscriptionPlanId() {
        return subscriptionPlanId;
    }

    public String getSubscriptionPlanTitle() {
        return subscriptionPlanTitle;
    }

    public String getSubscriptionPlanAbb() {
        return subscriptionPlanAbb;
    }

    public int getSubscriptionPlanHasImage() {
        return subscriptionPlanHasImage;
    }

    public String getSubscriptionPlanImageLink() {
        return subscriptionPlanImageLink;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public double getChargePerStudent() {
        return chargePerStudent;
    }

    public String getNumberOfActiveClients() {
        return numberOfActiveClients;
    }
}
