package in.thinktek.aayaa.viewholder.manageSubscriptions;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageSubscriptionsPlansAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int manageSubscriptionsPlanRootLayout;
    private int manageSubscriptionsPlanAdapterPosition;

    private int subscriptionPlanId;
    private String subscriptionPlanTitle;
    private String subscriptionPlanAbb;
    private int subscriptionPlanHasImage;
    private String subscriptionPlanImageLink;
    private int numberOfDays;
    private double chargePerStudent;
    private String numberOfActiveClients;

    private String dateCreated;

    ManageSubscriptionsPlansAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageSubscriptionsPlansAbstractModelItem) {
            ManageSubscriptionsPlansAbstractModelItem inItem = (ManageSubscriptionsPlansAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    int getManageSubscriptionsPlanRootLayout() {
        return manageSubscriptionsPlanRootLayout;
    }

    public void setManageSubscriptionsPlanRootLayout(int manageSubscriptionsPlanRootLayout) {
        this.manageSubscriptionsPlanRootLayout = manageSubscriptionsPlanRootLayout;
    }

    public int getManageSubscriptionsPlanAdapterPosition() {
        return manageSubscriptionsPlanAdapterPosition;
    }

    void setManageSubscriptionsPlanAdapterPosition(int manageSubscriptionsPlanAdapterPosition) {
        this.manageSubscriptionsPlanAdapterPosition = manageSubscriptionsPlanAdapterPosition;
    }

    public int getSubscriptionPlanId() {
        return subscriptionPlanId;
    }

    public void setSubscriptionPlanId(int subscriptionPlanId) {
        this.subscriptionPlanId = subscriptionPlanId;
    }

    public String getSubscriptionPlanTitle() {
        return subscriptionPlanTitle;
    }

    public void setSubscriptionPlanTitle(String subscriptionPlanTitle) {
        this.subscriptionPlanTitle = subscriptionPlanTitle;
    }

    public String getSubscriptionPlanAbb() {
        return subscriptionPlanAbb;
    }

    public void setSubscriptionPlanAbb(String subscriptionPlanAbb) {
        this.subscriptionPlanAbb = subscriptionPlanAbb;
    }

    public int getSubscriptionPlanHasImage() {
        return subscriptionPlanHasImage;
    }

    public void setSubscriptionPlanHasImage(int subscriptionPlanHasImage) {
        this.subscriptionPlanHasImage = subscriptionPlanHasImage;
    }

    public String getSubscriptionPlanImageLink() {
        return subscriptionPlanImageLink;
    }

    public void setSubscriptionPlanImageLink(String subscriptionPlanImageLink) {
        this.subscriptionPlanImageLink = subscriptionPlanImageLink;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public void setNumberOfDays(int numberOfDays) {
        this.numberOfDays = numberOfDays;
    }

    public double getChargePerStudent() {
        return chargePerStudent;
    }

    public void setChargePerStudent(double chargePerStudent) {
        this.chargePerStudent = chargePerStudent;
    }

    public String getNumberOfActiveClients() {
        return numberOfActiveClients;
    }

    public void setNumberOfActiveClients(String numberOfActiveClients) {
        this.numberOfActiveClients = numberOfActiveClients;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}