package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class ManageSubscriptionsClientsModel {
    @SerializedName("1")
    private final int subscriptionClientId;
    @SerializedName("2")
    private final String schoolTitle;
    @SerializedName("3")
    private final String schoolAbb;
    @SerializedName("4")
    private final int schoolHasImage;
    @SerializedName("5")
    private final String schoolImageLink;
    @SerializedName("6")
    private final int schoolIsActive;

    @SerializedName("7")
    private final String subscriptionStreamTitle;
    @SerializedName("8")
    private final String subscriptionPlanTitle;
    
    @SerializedName("9")
    private final int subscriptionBillNumberOfActiveUsers;
    @SerializedName("a")
    private final int subscriptionBillNumberOfActiveStudents;
    @SerializedName("b")
    private final String subscriptionClientTotalPaidAmount;

    @SerializedName("c")
    private final String dateCreated;

    public ManageSubscriptionsClientsModel(int subscriptionClientId, String schoolTitle, String schoolAbb,
                                           int schoolHasImage, String schoolImageLink, int schoolIsActive,
                                           String subscriptionStreamTitle, String subscriptionPlanTitle,
                                           int subscriptionBillNumberOfActiveUsers, int subscriptionBillNumberOfActiveStudents,
                                           String subscriptionClientTotalPaidAmount, String dateCreated) {
        this.subscriptionClientId = subscriptionClientId;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolIsActive = schoolIsActive;
        this.subscriptionStreamTitle = subscriptionStreamTitle;
        this.subscriptionPlanTitle = subscriptionPlanTitle;
        this.subscriptionBillNumberOfActiveUsers = subscriptionBillNumberOfActiveUsers;
        this.subscriptionBillNumberOfActiveStudents = subscriptionBillNumberOfActiveStudents;
        this.subscriptionClientTotalPaidAmount = subscriptionClientTotalPaidAmount;
        this.dateCreated = dateCreated;
    }

    public int getSubscriptionClientId() {
        return subscriptionClientId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public String getSubscriptionStreamTitle() {
        return subscriptionStreamTitle;
    }

    public String getSubscriptionPlanTitle() {
        return subscriptionPlanTitle;
    }

    public int getSubscriptionBillNumberOfActiveUsers() {
        return subscriptionBillNumberOfActiveUsers;
    }

    public int getSubscriptionBillNumberOfActiveStudents() {
        return subscriptionBillNumberOfActiveStudents;
    }

    public String getSubscriptionClientTotalPaidAmount() {
        return subscriptionClientTotalPaidAmount;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
