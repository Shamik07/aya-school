package in.thinktek.aayaa.model.lists.manageSubscriptions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class BillingCurrentPlanModel {
    @SerializedName("0")
    private final int subscriptionBillPlanId;
    @SerializedName("1")
    private final int subscriptionBillId;
    @SerializedName("2")
    private final String subscriptionBillTitle;


    @SerializedName("3")
    private final String subscriptionBillPlanName;
    @SerializedName("4")
    private final String subscriptionBillPlanAbb;
    @SerializedName("5")
    private final int subscriptionBillPlanHasImage;
    @SerializedName("6")
    private final String subscriptionBillPlanImageLink;

    @SerializedName("7")
    private final String subscriptionBillClientName;
    @SerializedName("8")
    private final String subscriptionBillClientAbb;
    @SerializedName("9")
    private final int subscriptionBillClientHasImage;
    @SerializedName("a")
    private final String subscriptionBillClientImageLink;

    @SerializedName("b")
    private final int billIsPaid;
    @SerializedName("c")
    private final int numberOfGraceDaysLeft;
    @SerializedName("d")
    private final int planIsPrepaid;

    @SerializedName("e")
    private final int billIsActive;
    @SerializedName("f")
    private final int numberOfActiveStudents;
    @SerializedName("g")
    private final String chargePerActiveStudent;
    @SerializedName("h")
    private final String chargeForActiveStudents;
    @SerializedName("i")
    private final int numberOfSmsSent;
    @SerializedName("j")
    private final String chargePerSmsSent;
    @SerializedName("k")
    private final String chargeForSmsSent;

    @SerializedName("l")
    private final int numberOfApiCalls;
    @SerializedName("m")
    private final String totalSizeOfApiCalls;
    @SerializedName("n")
    private final int numberOfFirebaseMessages;
    @SerializedName("o")
    private final String totalSizeOfFirebaseStorage;

    @SerializedName("p")
    private final String totalBillPreTax;
    @SerializedName("q")
    private final String billTaxRate;
    @SerializedName("r")
    private final String billTaxTitle;
    @SerializedName("s")
    private final String billTaxedAmount;
    @SerializedName("t")
    private final String totalBillPostTax;

    @SerializedName("u")
    private final String collectedByUserName;
    @SerializedName("v")
    private final String collectedByPhoneNumber;
    @SerializedName("w")
    private final String collectedByEmail;
    @SerializedName("x")
    private final String collectedByUserAbb;
    @SerializedName("y")
    private final String collectedByUserSubAccountType;
    @SerializedName("z")
    private final String collectedByUserImageLink;
    @SerializedName("a1")
    private final int collectedByUserHasImage;

    @SerializedName("a2")
    private final String collectedMode;
    @SerializedName("a3")
    private final String collectedModeDetails;
    @SerializedName("a4")
    private final int prePaidNumberOfStudents;
    @SerializedName("a5")
    private final String dateOfCommencement;
    @SerializedName("a6")
    private final int isDeleted;

    @SerializedName("a7")
    private final int billIsOverdue;
    @SerializedName("a8")
    private final int billIsOnGrace;
    @SerializedName("a9")
    private final int isBillFinal;

    @SerializedName("b1")
    private final int numberOfPlanDaysLeft;
    @SerializedName("b2")
    private final String dateOfExpiry;
    @SerializedName("b3")
    private final String dateOfGraceExpiry;
    @SerializedName("b4")
    private final String dateCollected;

    @SerializedName("b5")
    private final int numberOfActiveUsers;
    @SerializedName("b6")
    private final int numberOfActiveExStudents;
    @SerializedName("b7")
    private final int numberOfActiveTeachers;
    @SerializedName("b8")
    private final int numberOfActiveStaff;
    @SerializedName("b9")
    private final int numberOfActivePrincipals;
    @SerializedName("c1")
    private final int numberOfActiveTrustees;
    @SerializedName("c2")
    private final int numberOfActiveSchoolAdmins;
    @SerializedName("c3")
    private final int numberOfActiveGuardians;

    @SerializedName("c4")
    private final int numberOfStudents;
    @SerializedName("c5")
    private final int numberOfExStudents;
    @SerializedName("c6")
    private final int numberOfTeachers;
    @SerializedName("c7")
    private final int numberOfStaff;
    @SerializedName("c8")
    private final int numberOfPrincipals;
    @SerializedName("c9")
    private final int numberOfTrustees;
    @SerializedName("d1")
    private final int numberOfSchoolAdmins;
    @SerializedName("d2")
    private final int numberOfGuardians;
    @SerializedName("d3")
    private final int numberOfUsers;

    @SerializedName("d4")
    private final int isActive;
    @SerializedName("d5")
    private final String reasonForDeactivation;
    @SerializedName("d6")
    private final String receiverUpiId;
    @SerializedName("d7")
    private final String gstin;

    public BillingCurrentPlanModel(int subscriptionBillPlanId, int subscriptionBillId, String subscriptionBillTitle,
                                   String subscriptionBillPlanName, String subscriptionBillPlanAbb, int subscriptionBillPlanHasImage,
                                   String subscriptionBillPlanImageLink, String subscriptionBillClientName,
                                   String subscriptionBillClientAbb, int subscriptionBillClientHasImage,
                                   String subscriptionBillClientImageLink, int billIsPaid, int numberOfGraceDaysLeft,
                                   int planIsPrepaid, int billIsActive, int numberOfActiveStudents,
                                   String chargePerActiveStudent, String chargeForActiveStudents, int numberOfSmsSent,
                                   String chargePerSmsSent, String chargeForSmsSent, int numberOfApiCalls,
                                   String totalSizeOfApiCalls, int numberOfFirebaseMessages, String totalSizeOfFirebaseStorage,
                                   String totalBillPreTax, String billTaxRate, String billTaxTitle, String billTaxedAmount,
                                   String totalBillPostTax, String collectedByUserName, String collectedByPhoneNumber,
                                   String collectedByEmail, String collectedByUserAbb, String collectedByUserSubAccountType,
                                   String collectedByUserImageLink, int collectedByUserHasImage, String collectedMode,
                                   String collectedModeDetails, int prePaidNumberOfStudents, String dateOfCommencement,
                                   int isDeleted, int billIsOverdue, int billIsOnGrace, int isBillFinal, int numberOfPlanDaysLeft,
                                   String dateOfExpiry, String dateOfGraceExpiry, String dateCollected, int numberOfActiveUsers,
                                   int numberOfActiveExStudents, int numberOfActiveTeachers, int numberOfActiveStaff,
                                   int numberOfActivePrincipals, int numberOfActiveTrustees, int numberOfActiveSchoolAdmins,
                                   int numberOfActiveGuardians, int numberOfStudents, int numberOfExStudents,
                                   int numberOfTeachers, int numberOfStaff, int numberOfPrincipals, int numberOfTrustees,
                                   int numberOfSchoolAdmins, int numberOfGuardians, int numberOfUsers,
                                   int isActive, String reasonForDeactivation, String receiverUpiId,
                                   String gstin) {
        this.subscriptionBillPlanId = subscriptionBillPlanId;
        this.subscriptionBillId = subscriptionBillId;
        this.subscriptionBillTitle = subscriptionBillTitle;
        this.subscriptionBillPlanName = subscriptionBillPlanName;
        this.subscriptionBillPlanAbb = subscriptionBillPlanAbb;
        this.subscriptionBillPlanHasImage = subscriptionBillPlanHasImage;
        this.subscriptionBillPlanImageLink = subscriptionBillPlanImageLink;
        this.subscriptionBillClientName = subscriptionBillClientName;
        this.subscriptionBillClientAbb = subscriptionBillClientAbb;
        this.subscriptionBillClientHasImage = subscriptionBillClientHasImage;
        this.subscriptionBillClientImageLink = subscriptionBillClientImageLink;
        this.billIsPaid = billIsPaid;
        this.numberOfGraceDaysLeft = numberOfGraceDaysLeft;
        this.planIsPrepaid = planIsPrepaid;
        this.billIsActive = billIsActive;
        this.numberOfActiveStudents = numberOfActiveStudents;
        this.chargePerActiveStudent = chargePerActiveStudent;
        this.chargeForActiveStudents = chargeForActiveStudents;
        this.numberOfSmsSent = numberOfSmsSent;
        this.chargePerSmsSent = chargePerSmsSent;
        this.chargeForSmsSent = chargeForSmsSent;
        this.numberOfApiCalls = numberOfApiCalls;
        this.totalSizeOfApiCalls = totalSizeOfApiCalls;
        this.numberOfFirebaseMessages = numberOfFirebaseMessages;
        this.totalSizeOfFirebaseStorage = totalSizeOfFirebaseStorage;
        this.totalBillPreTax = totalBillPreTax;
        this.billTaxRate = billTaxRate;
        this.billTaxTitle = billTaxTitle;
        this.billTaxedAmount = billTaxedAmount;
        this.totalBillPostTax = totalBillPostTax;
        this.collectedByUserName = collectedByUserName;
        this.collectedByPhoneNumber = collectedByPhoneNumber;
        this.collectedByEmail = collectedByEmail;
        this.collectedByUserAbb = collectedByUserAbb;
        this.collectedByUserSubAccountType = collectedByUserSubAccountType;
        this.collectedByUserImageLink = collectedByUserImageLink;
        this.collectedByUserHasImage = collectedByUserHasImage;
        this.collectedMode = collectedMode;
        this.collectedModeDetails = collectedModeDetails;
        this.prePaidNumberOfStudents = prePaidNumberOfStudents;
        this.dateOfCommencement = dateOfCommencement;
        this.isDeleted = isDeleted;
        this.billIsOverdue = billIsOverdue;
        this.billIsOnGrace = billIsOnGrace;
        this.isBillFinal = isBillFinal;
        this.numberOfPlanDaysLeft = numberOfPlanDaysLeft;
        this.dateOfExpiry = dateOfExpiry;
        this.dateOfGraceExpiry = dateOfGraceExpiry;
        this.dateCollected = dateCollected;
        this.numberOfActiveUsers = numberOfActiveUsers;
        this.numberOfActiveExStudents = numberOfActiveExStudents;
        this.numberOfActiveTeachers = numberOfActiveTeachers;
        this.numberOfActiveStaff = numberOfActiveStaff;
        this.numberOfActivePrincipals = numberOfActivePrincipals;
        this.numberOfActiveTrustees = numberOfActiveTrustees;
        this.numberOfActiveSchoolAdmins = numberOfActiveSchoolAdmins;
        this.numberOfActiveGuardians = numberOfActiveGuardians;
        this.numberOfStudents = numberOfStudents;
        this.numberOfExStudents = numberOfExStudents;
        this.numberOfTeachers = numberOfTeachers;
        this.numberOfStaff = numberOfStaff;
        this.numberOfPrincipals = numberOfPrincipals;
        this.numberOfTrustees = numberOfTrustees;
        this.numberOfSchoolAdmins = numberOfSchoolAdmins;
        this.numberOfGuardians = numberOfGuardians;
        this.numberOfUsers = numberOfUsers;
        this.isActive = isActive;
        this.reasonForDeactivation = reasonForDeactivation;
        this.receiverUpiId = receiverUpiId;
        this.gstin = gstin;
    }

    public int getSubscriptionBillPlanId() {
        return subscriptionBillPlanId;
    }

    public int getSubscriptionBillId() {
        return subscriptionBillId;
    }

    public String getSubscriptionBillTitle() {
        return subscriptionBillTitle;
    }

    public String getSubscriptionBillPlanName() {
        return subscriptionBillPlanName;
    }

    public String getSubscriptionBillPlanAbb() {
        return subscriptionBillPlanAbb;
    }

    public int getSubscriptionBillPlanHasImage() {
        return subscriptionBillPlanHasImage;
    }

    public String getSubscriptionBillPlanImageLink() {
        return subscriptionBillPlanImageLink;
    }

    public String getSubscriptionBillClientName() {
        return subscriptionBillClientName;
    }

    public String getSubscriptionBillClientAbb() {
        return subscriptionBillClientAbb;
    }

    public int getSubscriptionBillClientHasImage() {
        return subscriptionBillClientHasImage;
    }

    public String getSubscriptionBillClientImageLink() {
        return subscriptionBillClientImageLink;
    }

    public int getBillIsPaid() {
        return billIsPaid;
    }

    public int getNumberOfGraceDaysLeft() {
        return numberOfGraceDaysLeft;
    }

    public int getBillIsActive() {
        return billIsActive;
    }

    public int getNumberOfActiveStudents() {
        return numberOfActiveStudents;
    }

    public String getChargePerActiveStudent() {
        return chargePerActiveStudent;
    }

    public String getChargeForActiveStudents() {
        return chargeForActiveStudents;
    }

    public int getNumberOfSmsSent() {
        return numberOfSmsSent;
    }

    public String getChargePerSmsSent() {
        return chargePerSmsSent;
    }

    public String getChargeForSmsSent() {
        return chargeForSmsSent;
    }

    public int getNumberOfApiCalls() {
        return numberOfApiCalls;
    }

    public String getTotalSizeOfApiCalls() {
        return totalSizeOfApiCalls;
    }

    public int getNumberOfFirebaseMessages() {
        return numberOfFirebaseMessages;
    }

    public String getTotalSizeOfFirebaseStorage() {
        return totalSizeOfFirebaseStorage;
    }

    public String getTotalBillPreTax() {
        return totalBillPreTax;
    }

    public String getBillTaxRate() {
        return billTaxRate;
    }

    public String getBillTaxTitle() {
        return billTaxTitle;
    }

    public String getBillTaxedAmount() {
        return billTaxedAmount;
    }

    public String getTotalBillPostTax() {
        return totalBillPostTax;
    }

    public String getCollectedByUserName() {
        return collectedByUserName;
    }

    public String getCollectedByPhoneNumber() {
        return collectedByPhoneNumber;
    }

    public String getCollectedByEmail() {
        return collectedByEmail;
    }

    public String getCollectedByUserAbb() {
        return collectedByUserAbb;
    }

    public String getCollectedByUserSubAccountType() {
        return collectedByUserSubAccountType;
    }

    public String getCollectedByUserImageLink() {
        return collectedByUserImageLink;
    }

    public int getCollectedByUserHasImage() {
        return collectedByUserHasImage;
    }

    public String getCollectedMode() {
        return collectedMode;
    }

    public String getCollectedModeDetails() {
        return collectedModeDetails;
    }

    public int getPrePaidNumberOfStudents() {
        return prePaidNumberOfStudents;
    }

    public String getDateOfCommencement() {
        return dateOfCommencement;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getBillIsOverdue() {
        return billIsOverdue;
    }

    public int getBillIsOnGrace() {
        return billIsOnGrace;
    }

    public int getIsBillFinal() {
        return isBillFinal;
    }

    public int getNumberOfPlanDaysLeft() {
        return numberOfPlanDaysLeft;
    }

    public String getDateOfExpiry() {
        return dateOfExpiry;
    }

    public String getDateOfGraceExpiry() {
        return dateOfGraceExpiry;
    }

    public String getDateCollected() {
        return dateCollected;
    }

    public int getNumberOfActiveUsers() {
        return numberOfActiveUsers;
    }

    public int getNumberOfActiveExStudents() {
        return numberOfActiveExStudents;
    }

    public int getNumberOfActiveTeachers() {
        return numberOfActiveTeachers;
    }

    public int getNumberOfActiveStaff() {
        return numberOfActiveStaff;
    }

    public int getNumberOfActivePrincipals() {
        return numberOfActivePrincipals;
    }

    public int getNumberOfActiveTrustees() {
        return numberOfActiveTrustees;
    }

    public int getNumberOfActiveSchoolAdmins() {
        return numberOfActiveSchoolAdmins;
    }

    public int getNumberOfActiveGuardians() {
        return numberOfActiveGuardians;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public int getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public int getNumberOfStaff() {
        return numberOfStaff;
    }

    public int getNumberOfPrincipals() {
        return numberOfPrincipals;
    }

    public int getNumberOfTrustees() {
        return numberOfTrustees;
    }

    public int getNumberOfSchoolAdmins() {
        return numberOfSchoolAdmins;
    }

    public int getNumberOfGuardians() {
        return numberOfGuardians;
    }

    public int getNumberOfUsers() {
        return numberOfUsers;
    }

    public int getPlanIsPrepaid() {
        return planIsPrepaid;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }
}
