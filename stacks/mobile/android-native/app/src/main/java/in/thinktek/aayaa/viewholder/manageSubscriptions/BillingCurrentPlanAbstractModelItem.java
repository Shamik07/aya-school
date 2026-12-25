package in.thinktek.aayaa.viewholder.manageSubscriptions;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class BillingCurrentPlanAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int subscriptionBillPlanId;
    private int subscriptionBillId;
    private String subscriptionBillTitle;
    private String subscriptionBillPlanName;
    private String subscriptionBillPlanAbb;
    private int subscriptionBillPlanHasImage;
    private String subscriptionBillPlanImageLink;

    private String subscriptionBillClientName;
    private String subscriptionBillClientAbb;
    private int subscriptionBillClientHasImage;
    private String subscriptionBillClientImageLink;

    private int billIsPaid;
    private int numberOfGraceDaysLeft;

    private int billIsActive;
    private int numberOfActiveStudents;
    private String chargePerActiveStudent;
    private String chargeForActiveStudents;
    private int numberOfSmsSent;
    private String chargePerSmsSent;
    private String chargeForSmsSent;

    private int numberOfApiCalls;
    private String totalSizeOfApiCalls;
    private int numberOfFirebaseMessages;
    private String totalSizeOfFirebaseStorage;

    private String totalBillPreTax;
    private String billTaxRate;
    private String billTaxTitle;
    private String billTaxedAmount;
    private String totalBillPostTax;

    private String collectedByUserName;
    private String collectedByPhoneNumber;
    private String collectedByEmail;
    private String collectedByUserAbb;
    private String collectedByUserSubAccountType;
    private String collectedByUserImageLink;
    private int collectedByUserHasImage;

    private String collectedMode;
    private String collectedModeDetails;
    private int prePaidNumberOfStudents;
    private String dateOfCommencement;
    private int isDeleted;

    private int billIsOverdue;
    private int billIsOnGrace;
    private int isBillFinal;
    private int isPrePaid;

    private int numberOfPlanDaysLeft;
    private String dateOfExpiry;
    private String dateOfGraceExpiry;
    private String dateCollected;

    private int numberOfActiveUsers;
    private int numberOfActiveExStudents;
    private int numberOfActiveTeachers;
    private int numberOfActiveStaff;
    private int numberOfActivePrincipals;
    private int numberOfActiveTrustees;
    private int numberOfActiveSchoolAdmins;
    private int numberOfActiveGuardians;

    private int numberOfStudents;
    private int numberOfExStudents;
    private int numberOfTeachers;
    private int numberOfStaff;
    private int numberOfPrincipals;
    private int numberOfTrustees;
    private int numberOfSchoolAdmins;
    private int numberOfGuardians;
    private int numberOfUsers;

    private int isActive;
    private String reasonForDeactivation;
    private String receiverUpiId;
    private String gstin;

    BillingCurrentPlanAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof BillingCurrentPlanAbstractModelItem) {
            BillingCurrentPlanAbstractModelItem inItem = (BillingCurrentPlanAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getSubscriptionBillPlanId() {
        return subscriptionBillPlanId;
    }

    public void setSubscriptionBillPlanId(int subscriptionBillPlanId) {
        this.subscriptionBillPlanId = subscriptionBillPlanId;
    }

    public int getSubscriptionBillId() {
        return subscriptionBillId;
    }

    public void setSubscriptionBillId(int subscriptionBillId) {
        this.subscriptionBillId = subscriptionBillId;
    }

    public String getSubscriptionBillTitle() {
        return subscriptionBillTitle;
    }

    public void setSubscriptionBillTitle(String subscriptionBillTitle) {
        this.subscriptionBillTitle = subscriptionBillTitle;
    }

    public String getSubscriptionBillPlanName() {
        return subscriptionBillPlanName;
    }

    public void setSubscriptionBillPlanName(String subscriptionBillPlanName) {
        this.subscriptionBillPlanName = subscriptionBillPlanName;
    }

    public String getSubscriptionBillPlanAbb() {
        return subscriptionBillPlanAbb;
    }

    public void setSubscriptionBillPlanAbb(String subscriptionBillPlanAbb) {
        this.subscriptionBillPlanAbb = subscriptionBillPlanAbb;
    }

    public int getSubscriptionBillPlanHasImage() {
        return subscriptionBillPlanHasImage;
    }

    public void setSubscriptionBillPlanHasImage(int subscriptionBillPlanHasImage) {
        this.subscriptionBillPlanHasImage = subscriptionBillPlanHasImage;
    }

    public String getSubscriptionBillPlanImageLink() {
        return subscriptionBillPlanImageLink;
    }

    public void setSubscriptionBillPlanImageLink(String subscriptionBillPlanImageLink) {
        this.subscriptionBillPlanImageLink = subscriptionBillPlanImageLink;
    }

    public String getSubscriptionBillClientName() {
        return subscriptionBillClientName;
    }

    public void setSubscriptionBillClientName(String subscriptionBillClientName) {
        this.subscriptionBillClientName = subscriptionBillClientName;
    }

    public String getSubscriptionBillClientAbb() {
        return subscriptionBillClientAbb;
    }

    public void setSubscriptionBillClientAbb(String subscriptionBillClientAbb) {
        this.subscriptionBillClientAbb = subscriptionBillClientAbb;
    }

    public int getSubscriptionBillClientHasImage() {
        return subscriptionBillClientHasImage;
    }

    public void setSubscriptionBillClientHasImage(int subscriptionBillClientHasImage) {
        this.subscriptionBillClientHasImage = subscriptionBillClientHasImage;
    }

    public String getSubscriptionBillClientImageLink() {
        return subscriptionBillClientImageLink;
    }

    public void setSubscriptionBillClientImageLink(String subscriptionBillClientImageLink) {
        this.subscriptionBillClientImageLink = subscriptionBillClientImageLink;
    }

    public int getBillIsPaid() {
        return billIsPaid;
    }

    public void setBillIsPaid(int billIsPaid) {
        this.billIsPaid = billIsPaid;
    }

    public int getNumberOfGraceDaysLeft() {
        return numberOfGraceDaysLeft;
    }

    public void setNumberOfGraceDaysLeft(int numberOfGraceDaysLeft) {
        this.numberOfGraceDaysLeft = numberOfGraceDaysLeft;
    }

    public int getBillIsActive() {
        return billIsActive;
    }

    public void setBillIsActive(int billIsActive) {
        this.billIsActive = billIsActive;
    }

    public int getNumberOfActiveStudents() {
        return numberOfActiveStudents;
    }

    public void setNumberOfActiveStudents(int numberOfActiveStudents) {
        this.numberOfActiveStudents = numberOfActiveStudents;
    }

    public String getChargePerActiveStudent() {
        return chargePerActiveStudent;
    }

    public void setChargePerActiveStudent(String chargePerActiveStudent) {
        this.chargePerActiveStudent = chargePerActiveStudent;
    }

    public String getChargeForActiveStudents() {
        return chargeForActiveStudents;
    }

    public void setChargeForActiveStudents(String chargeForActiveStudents) {
        this.chargeForActiveStudents = chargeForActiveStudents;
    }

    public int getNumberOfSmsSent() {
        return numberOfSmsSent;
    }

    public void setNumberOfSmsSent(int numberOfSmsSent) {
        this.numberOfSmsSent = numberOfSmsSent;
    }

    public String getChargePerSmsSent() {
        return chargePerSmsSent;
    }

    public void setChargePerSmsSent(String chargePerSmsSent) {
        this.chargePerSmsSent = chargePerSmsSent;
    }

    public String getChargeForSmsSent() {
        return chargeForSmsSent;
    }

    public void setChargeForSmsSent(String chargeForSmsSent) {
        this.chargeForSmsSent = chargeForSmsSent;
    }

    public int getNumberOfApiCalls() {
        return numberOfApiCalls;
    }

    public void setNumberOfApiCalls(int numberOfApiCalls) {
        this.numberOfApiCalls = numberOfApiCalls;
    }

    public String getTotalSizeOfApiCalls() {
        return totalSizeOfApiCalls;
    }

    public void setTotalSizeOfApiCalls(String totalSizeOfApiCalls) {
        this.totalSizeOfApiCalls = totalSizeOfApiCalls;
    }

    public int getNumberOfFirebaseMessages() {
        return numberOfFirebaseMessages;
    }

    public void setNumberOfFirebaseMessages(int numberOfFirebaseMessages) {
        this.numberOfFirebaseMessages = numberOfFirebaseMessages;
    }

    public String getTotalSizeOfFirebaseStorage() {
        return totalSizeOfFirebaseStorage;
    }

    public void setTotalSizeOfFirebaseStorage(String totalSizeOfFirebaseStorage) {
        this.totalSizeOfFirebaseStorage = totalSizeOfFirebaseStorage;
    }

    public String getTotalBillPreTax() {
        return totalBillPreTax;
    }

    public void setTotalBillPreTax(String totalBillPreTax) {
        this.totalBillPreTax = totalBillPreTax;
    }

    public String getBillTaxRate() {
        return billTaxRate;
    }

    public void setBillTaxRate(String billTaxRate) {
        this.billTaxRate = billTaxRate;
    }

    public String getBillTaxTitle() {
        return billTaxTitle;
    }

    public void setBillTaxTitle(String billTaxTitle) {
        this.billTaxTitle = billTaxTitle;
    }

    public String getBillTaxedAmount() {
        return billTaxedAmount;
    }

    public void setBillTaxedAmount(String billTaxedAmount) {
        this.billTaxedAmount = billTaxedAmount;
    }

    public String getTotalBillPostTax() {
        return totalBillPostTax;
    }

    public void setTotalBillPostTax(String totalBillPostTax) {
        this.totalBillPostTax = totalBillPostTax;
    }

    public String getCollectedByUserName() {
        return collectedByUserName;
    }

    public void setCollectedByUserName(String collectedByUserName) {
        this.collectedByUserName = collectedByUserName;
    }

    public String getCollectedByPhoneNumber() {
        return collectedByPhoneNumber;
    }

    public void setCollectedByPhoneNumber(String collectedByPhoneNumber) {
        this.collectedByPhoneNumber = collectedByPhoneNumber;
    }

    public String getCollectedByEmail() {
        return collectedByEmail;
    }

    public void setCollectedByEmail(String collectedByEmail) {
        this.collectedByEmail = collectedByEmail;
    }

    public String getCollectedByUserAbb() {
        return collectedByUserAbb;
    }

    public void setCollectedByUserAbb(String collectedByUserAbb) {
        this.collectedByUserAbb = collectedByUserAbb;
    }

    public String getCollectedByUserSubAccountType() {
        return collectedByUserSubAccountType;
    }

    public void setCollectedByUserSubAccountType(String collectedByUserSubAccountType) {
        this.collectedByUserSubAccountType = collectedByUserSubAccountType;
    }

    public String getCollectedByUserImageLink() {
        return collectedByUserImageLink;
    }

    public void setCollectedByUserImageLink(String collectedByUserImageLink) {
        this.collectedByUserImageLink = collectedByUserImageLink;
    }

    public int getCollectedByUserHasImage() {
        return collectedByUserHasImage;
    }

    public void setCollectedByUserHasImage(int collectedByUserHasImage) {
        this.collectedByUserHasImage = collectedByUserHasImage;
    }

    public String getCollectedMode() {
        return collectedMode;
    }

    public void setCollectedMode(String collectedMode) {
        this.collectedMode = collectedMode;
    }

    public String getCollectedModeDetails() {
        return collectedModeDetails;
    }

    public void setCollectedModeDetails(String collectedModeDetails) {
        this.collectedModeDetails = collectedModeDetails;
    }

    public int getPrePaidNumberOfStudents() {
        return prePaidNumberOfStudents;
    }

    public void setPrePaidNumberOfStudents(int prePaidNumberOfStudents) {
        this.prePaidNumberOfStudents = prePaidNumberOfStudents;
    }

    public String getDateOfCommencement() {
        return dateOfCommencement;
    }

    public void setDateOfCommencement(String dateOfCommencement) {
        this.dateOfCommencement = dateOfCommencement;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    public int getBillIsOverdue() {
        return billIsOverdue;
    }

    public void setBillIsOverdue(int billIsOverdue) {
        this.billIsOverdue = billIsOverdue;
    }

    public int getBillIsOnGrace() {
        return billIsOnGrace;
    }

    public void setBillIsOnGrace(int billIsOnGrace) {
        this.billIsOnGrace = billIsOnGrace;
    }

    public int getIsBillFinal() {
        return isBillFinal;
    }

    public void setIsBillFinal(int isBillFinal) {
        this.isBillFinal = isBillFinal;
    }

    public int getNumberOfPlanDaysLeft() {
        return numberOfPlanDaysLeft;
    }

    public void setNumberOfPlanDaysLeft(int numberOfPlanDaysLeft) {
        this.numberOfPlanDaysLeft = numberOfPlanDaysLeft;
    }

    public String getDateOfExpiry() {
        return dateOfExpiry;
    }

    public void setDateOfExpiry(String dateOfExpiry) {
        this.dateOfExpiry = dateOfExpiry;
    }

    public String getDateOfGraceExpiry() {
        return dateOfGraceExpiry;
    }

    public void setDateOfGraceExpiry(String dateOfGraceExpiry) {
        this.dateOfGraceExpiry = dateOfGraceExpiry;
    }

    public String getDateCollected() {
        return dateCollected;
    }

    public void setDateCollected(String dateCollected) {
        this.dateCollected = dateCollected;
    }

    public int getNumberOfActiveUsers() {
        return numberOfActiveUsers;
    }

    public void setNumberOfActiveUsers(int numberOfActiveUsers) {
        this.numberOfActiveUsers = numberOfActiveUsers;
    }

    public int getNumberOfActiveExStudents() {
        return numberOfActiveExStudents;
    }

    public void setNumberOfActiveExStudents(int numberOfActiveExStudents) {
        this.numberOfActiveExStudents = numberOfActiveExStudents;
    }

    public int getNumberOfActiveTeachers() {
        return numberOfActiveTeachers;
    }

    public void setNumberOfActiveTeachers(int numberOfActiveTeachers) {
        this.numberOfActiveTeachers = numberOfActiveTeachers;
    }

    public int getNumberOfActiveStaff() {
        return numberOfActiveStaff;
    }

    public void setNumberOfActiveStaff(int numberOfActiveStaff) {
        this.numberOfActiveStaff = numberOfActiveStaff;
    }

    public int getNumberOfActivePrincipals() {
        return numberOfActivePrincipals;
    }

    public void setNumberOfActivePrincipals(int numberOfActivePrincipals) {
        this.numberOfActivePrincipals = numberOfActivePrincipals;
    }

    public int getNumberOfActiveTrustees() {
        return numberOfActiveTrustees;
    }

    public void setNumberOfActiveTrustees(int numberOfActiveTrustees) {
        this.numberOfActiveTrustees = numberOfActiveTrustees;
    }

    public int getNumberOfActiveSchoolAdmins() {
        return numberOfActiveSchoolAdmins;
    }

    public void setNumberOfActiveSchoolAdmins(int numberOfActiveSchoolAdmins) {
        this.numberOfActiveSchoolAdmins = numberOfActiveSchoolAdmins;
    }

    public int getNumberOfActiveGuardians() {
        return numberOfActiveGuardians;
    }

    public void setNumberOfActiveGuardians(int numberOfActiveGuardians) {
        this.numberOfActiveGuardians = numberOfActiveGuardians;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public void setNumberOfExStudents(int numberOfExStudents) {
        this.numberOfExStudents = numberOfExStudents;
    }

    public int getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public void setNumberOfTeachers(int numberOfTeachers) {
        this.numberOfTeachers = numberOfTeachers;
    }

    public int getNumberOfStaff() {
        return numberOfStaff;
    }

    public void setNumberOfStaff(int numberOfStaff) {
        this.numberOfStaff = numberOfStaff;
    }

    public int getNumberOfPrincipals() {
        return numberOfPrincipals;
    }

    public void setNumberOfPrincipals(int numberOfPrincipals) {
        this.numberOfPrincipals = numberOfPrincipals;
    }

    public int getNumberOfTrustees() {
        return numberOfTrustees;
    }

    public void setNumberOfTrustees(int numberOfTrustees) {
        this.numberOfTrustees = numberOfTrustees;
    }

    public int getNumberOfSchoolAdmins() {
        return numberOfSchoolAdmins;
    }

    public void setNumberOfSchoolAdmins(int numberOfSchoolAdmins) {
        this.numberOfSchoolAdmins = numberOfSchoolAdmins;
    }

    public int getNumberOfGuardians() {
        return numberOfGuardians;
    }

    public void setNumberOfGuardians(int numberOfGuardians) {
        this.numberOfGuardians = numberOfGuardians;
    }

    public int getNumberOfUsers() {
        return numberOfUsers;
    }

    public void setNumberOfUsers(int numberOfUsers) {
        this.numberOfUsers = numberOfUsers;
    }

    public int getIsPrePaid() {
        return isPrePaid;
    }

    public void setIsPrePaid(int isPrePaid) {
        this.isPrePaid = isPrePaid;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public void setReasonForDeactivation(String reasonForDeactivation) {
        this.reasonForDeactivation = reasonForDeactivation;
    }

    public void setReceiverUpiId(String receiverUpiId) {
        this.receiverUpiId = receiverUpiId;
    }

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }
}