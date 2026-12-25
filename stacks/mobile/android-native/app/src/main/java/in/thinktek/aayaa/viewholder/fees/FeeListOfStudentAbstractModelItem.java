package in.thinktek.aayaa.viewholder.fees;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeeListOfStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    public int feeStudentId;
    public String studentName;
    public String studentAbb;
    public int studentHasImage;
    public String studentImageLink;
    public String studentUserSubAccountType;
    public String studentRollNumber;
    public int isPaid;
    public double amountPaid;
    public int lateFeeApplied;
    public double lateFee;
    public String collectedMethod;
    public String feePaidByUserName;
    public String feePaidByUserAbb;
    public String feePaidByUserSubAccountType;
    public String feePaidByUserImageLink;
    public int feePaidByUserHasImage;
    public String feePaidTimeStamp;
    public String datePaid;
    public String feeTitle;
    public int isOverDue;
    public int canRemove;
    public int isCompulsory;
    public String totalPreTax;
    public String taxRate;
    public String taxAmount;
    public String taxTitle;

    public String dateExpiryTag;
    public String dateExpiryDate;

    private String receiverUpiId;
    private String gstin;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;
    private View coordinatorLayout;

    FeeListOfStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeeListOfStudentAbstractModelItem) {
            FeeListOfStudentAbstractModelItem inItem = (FeeListOfStudentAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public void setFeeStudentId(int feeStudentId) {
        this.feeStudentId = feeStudentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public int getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(int isPaid) {
        this.isPaid = isPaid;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public int getLateFeeApplied() {
        return lateFeeApplied;
    }

    public void setLateFeeApplied(int lateFeeApplied) {
        this.lateFeeApplied = lateFeeApplied;
    }

    public double getLateFee() {
        return lateFee;
    }

    public void setLateFee(double lateFee) {
        this.lateFee = lateFee;
    }

    public String getCollectedMethod() {
        return collectedMethod;
    }

    public void setCollectedMethod(String collectedMethod) {
        this.collectedMethod = collectedMethod;
    }

    public String getFeePaidByUserName() {
        return feePaidByUserName;
    }

    public void setFeePaidByUserName(String feePaidByUserName) {
        this.feePaidByUserName = feePaidByUserName;
    }

    public String getFeePaidByUserAbb() {
        return feePaidByUserAbb;
    }

    public void setFeePaidByUserAbb(String feePaidByUserAbb) {
        this.feePaidByUserAbb = feePaidByUserAbb;
    }

    public String getFeePaidByUserSubAccountType() {
        return feePaidByUserSubAccountType;
    }

    public void setFeePaidByUserSubAccountType(String feePaidByUserSubAccountType) {
        this.feePaidByUserSubAccountType = feePaidByUserSubAccountType;
    }

    public String getFeePaidByUserImageLink() {
        return feePaidByUserImageLink;
    }

    public void setFeePaidByUserImageLink(String feePaidByUserImageLink) {
        this.feePaidByUserImageLink = feePaidByUserImageLink;
    }

    public int getFeePaidByUserHasImage() {
        return feePaidByUserHasImage;
    }

    public void setFeePaidByUserHasImage(int feePaidByUserHasImage) {
        this.feePaidByUserHasImage = feePaidByUserHasImage;
    }

    public String getFeePaidTimeStamp() {
        return feePaidTimeStamp;
    }

    public void setFeePaidTimeStamp(String feePaidTimeStamp) {
        this.feePaidTimeStamp = feePaidTimeStamp;
    }

    public String getDatePaid() {
        return datePaid;
    }

    public void setDatePaid(String datePaid) {
        this.datePaid = datePaid;
    }

    public int getIsOverDue() {
        return isOverDue;
    }

    public void setIsOverDue(int isOverDue) {
        this.isOverDue = isOverDue;
    }

    public int getCanRemove() {
        return canRemove;
    }

    public void setCanRemove(int canRemove) {
        this.canRemove = canRemove;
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

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getFeeTitle() {
        return feeTitle;
    }

    public void setFeeTitle(String feeTitle) {
        this.feeTitle = feeTitle;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public void setIsCompulsory(int isCompulsory) {
        this.isCompulsory = isCompulsory;
    }

    public String getTotalPreTax() {
        return totalPreTax;
    }

    public void setTotalPreTax(String totalPreTax) {
        this.totalPreTax = totalPreTax;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(String taxRate) {
        this.taxRate = taxRate;
    }

    public String getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(String taxAmount) {
        this.taxAmount = taxAmount;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public void setTaxTitle(String taxTitle) {
        this.taxTitle = taxTitle;
    }

    public String getDateExpiryTag() {
        return dateExpiryTag;
    }

    public void setDateExpiryTag(String dateExpiryTag) {
        this.dateExpiryTag = dateExpiryTag;
    }

    public String getDateExpiryDate() {
        return dateExpiryDate;
    }

    public void setDateExpiryDate(String dateExpiryDate) {
        this.dateExpiryDate = dateExpiryDate;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public void setReceiverUpiId(String receiverUpiId) {
        this.receiverUpiId = receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }
}