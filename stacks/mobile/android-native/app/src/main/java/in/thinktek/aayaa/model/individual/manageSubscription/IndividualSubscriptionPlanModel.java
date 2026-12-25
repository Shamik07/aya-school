package in.thinktek.aayaa.model.individual.manageSubscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSubscriptionPlanModel {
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
    private final int isDeleted;
    @SerializedName("7")
    private final String createdByUserName;
    @SerializedName("8")
    private final int createdByUserHasImage;
    @SerializedName("9")
    private final String createdByUserImageLink;
    @SerializedName("a")
    private final String createdByUserAbb;
    @SerializedName("b")
    private final String createdByUserSubAccountType;
    @SerializedName("c")
    private final String dateCreated;
    @SerializedName("d")
    private final String dateModified;

    @SerializedName("e")
    private final int numberOfPlanDays;
    @SerializedName("f")
    private final double chargePerStudent;
    @SerializedName("g")
    private final double chargePerSms;
    @SerializedName("h")
    private final String taxTitle;
    @SerializedName("i")
    private final double taxRate;
    @SerializedName("j")
    private final int prePaidNumberOfSms;

    @SerializedName("k")
    private final int isSmsFree;
    @SerializedName("l")
    private final int isPrePaid;
    @SerializedName("m")
    private final int numberOfActiveClients;
    @SerializedName("n")
    private final int numberOfGraceDays;

    public IndividualSubscriptionPlanModel(int subscriptionPlanId, String subscriptionPlanTitle, String subscriptionPlanAbb,
                                           int subscriptionPlanHasImage, String subscriptionPlanImageLink, int isDeleted,
                                           String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                           String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                                           String dateModified, int numberOfPlanDays, double chargePerStudent, double chargePerSms,
                                           String taxTitle, double taxRate, int prePaidNumberOfSms, int isSmsFree, int isPrePaid,
                                           int numberOfActiveClients, int numberOfGraceDays) {
        this.subscriptionPlanId = subscriptionPlanId;
        this.subscriptionPlanTitle = subscriptionPlanTitle;
        this.subscriptionPlanAbb = subscriptionPlanAbb;
        this.subscriptionPlanHasImage = subscriptionPlanHasImage;
        this.subscriptionPlanImageLink = subscriptionPlanImageLink;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.numberOfPlanDays = numberOfPlanDays;
        this.chargePerStudent = chargePerStudent;
        this.chargePerSms = chargePerSms;
        this.taxTitle = taxTitle;
        this.taxRate = taxRate;
        this.prePaidNumberOfSms = prePaidNumberOfSms;
        this.isSmsFree = isSmsFree;
        this.isPrePaid = isPrePaid;
        this.numberOfActiveClients = numberOfActiveClients;
        this.numberOfGraceDays = numberOfGraceDays;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getNumberOfPlanDays() {
        return numberOfPlanDays;
    }

    public double getChargePerStudent() {
        return chargePerStudent;
    }

    public double getChargePerSms() {
        return chargePerSms;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public int getPrePaidNumberOfSms() {
        return prePaidNumberOfSms;
    }

    public int getIsSmsFree() {
        return isSmsFree;
    }

    public int getIsPrePaid() {
        return isPrePaid;
    }

    public int getNumberOfActiveClients() {
        return numberOfActiveClients;
    }

    public int getNumberOfGraceDays() {
        return numberOfGraceDays;
    }
}
