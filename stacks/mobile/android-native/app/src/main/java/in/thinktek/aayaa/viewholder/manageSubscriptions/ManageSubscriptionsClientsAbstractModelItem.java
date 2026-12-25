package in.thinktek.aayaa.viewholder.manageSubscriptions;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageSubscriptionsClientsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int manageSubscriptionsClientRootLayout;
    private int manageSubscriptionsClientAdapterPosition;
    private int subscriptionClientId;

    private String schoolTitle;
    private String schoolAbb;
    private int schoolHasImage;
    private String schoolImageLink;
    private int schoolIsActive;

    private String subscriptionStreamTitle;
    private String subscriptionPlanTitle;

    private int subscriptionBillNumberOfActiveUsers;
    private int subscriptionBillNumberOfActiveStudents;
    private String subscriptionClientTotalPaidAmount;

    private String dateCreated;

    ManageSubscriptionsClientsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageSubscriptionsClientsAbstractModelItem) {
            ManageSubscriptionsClientsAbstractModelItem inItem = (ManageSubscriptionsClientsAbstractModelItem) inObject;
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

    int getManageSubscriptionsClientRootLayout() {
        return manageSubscriptionsClientRootLayout;
    }

    public void setManageSubscriptionsClientRootLayout(int manageSubscriptionsClientRootLayout) {
        this.manageSubscriptionsClientRootLayout = manageSubscriptionsClientRootLayout;
    }

    public int getManageSubscriptionsClientAdapterPosition() {
        return manageSubscriptionsClientAdapterPosition;
    }

    void setManageSubscriptionsClientAdapterPosition(int manageSubscriptionsClientAdapterPosition) {
        this.manageSubscriptionsClientAdapterPosition = manageSubscriptionsClientAdapterPosition;
    }

    public int getSubscriptionClientId() {
        return subscriptionClientId;
    }

    public void setSubscriptionClientId(int subscriptionClientId) {
        this.subscriptionClientId = subscriptionClientId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public void setSchoolAbb(String schoolAbb) {
        this.schoolAbb = schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public void setSchoolHasImage(int schoolHasImage) {
        this.schoolHasImage = schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public void setSchoolImageLink(String schoolImageLink) {
        this.schoolImageLink = schoolImageLink;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public void setSchoolIsActive(int schoolIsActive) {
        this.schoolIsActive = schoolIsActive;
    }

    public String getSubscriptionStreamTitle() {
        return subscriptionStreamTitle;
    }

    public void setSubscriptionStreamTitle(String subscriptionStreamTitle) {
        this.subscriptionStreamTitle = subscriptionStreamTitle;
    }

    public String getSubscriptionPlanTitle() {
        return subscriptionPlanTitle;
    }

    public void setSubscriptionPlanTitle(String subscriptionPlanTitle) {
        this.subscriptionPlanTitle = subscriptionPlanTitle;
    }

    public int getSubscriptionBillNumberOfActiveUsers() {
        return subscriptionBillNumberOfActiveUsers;
    }

    public void setSubscriptionBillNumberOfActiveUsers(int subscriptionBillNumberOfActiveUsers) {
        this.subscriptionBillNumberOfActiveUsers = subscriptionBillNumberOfActiveUsers;
    }

    public int getSubscriptionBillNumberOfActiveStudents() {
        return subscriptionBillNumberOfActiveStudents;
    }

    public void setSubscriptionBillNumberOfActiveStudents(int subscriptionBillNumberOfActiveStudents) {
        this.subscriptionBillNumberOfActiveStudents = subscriptionBillNumberOfActiveStudents;
    }

    public String getSubscriptionClientTotalPaidAmount() {
        return subscriptionClientTotalPaidAmount;
    }

    public void setSubscriptionClientTotalPaidAmount(String subscriptionClientTotalPaidAmount) {
        this.subscriptionClientTotalPaidAmount = subscriptionClientTotalPaidAmount;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}