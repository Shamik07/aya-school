package in.thinktek.aayaa.viewholder.fees;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeesPaidAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String title;
    private String description;
    private String totalPreTax;
    private int hasLateFee;
    private String lateFee;
    private String taxTitle;
    private String taxRate;
    private String taxAmount;
    private String totalPostTax;
    private int isCompulsory;
    private String feeType;
    private String feePaidTimeStamp;
    private String datePaid;
    private String feeUserName;
    private String feeUserSubAccountType;
    private String feeUserAbb;
    private int feeUserHasImage;
    private String feeUserImageLink;
    private String dateExpiry;
    private String collectedUserSubAccountType;
    private int feePaidByUserHasImage;
    private String feePaidByUserImageLink;
    private String feePaidByUserName;
    private String feePaidByUserAbb;
    private String collectedMethod;
    private String collectedMethodDetails;
    private String studentName;
    private String studentAbb;
    private String studentUserSubAccountType;
    private int studentHasImage;
    private String studentImageLink;
    private String feeStudentId;

    private int rootLayout;
    private int feeAdapterPosition;

    FeesPaidAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeesPaidAbstractModelItem) {
            FeesPaidAbstractModelItem inItem = (FeesPaidAbstractModelItem) inObject;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTotalPreTax() {
        return totalPreTax;
    }

    public void setTotalPreTax(String totalPreTax) {
        this.totalPreTax = totalPreTax;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public void setHasLateFee(int hasLateFee) {
        this.hasLateFee = hasLateFee;
    }

    public String getLateFee() {
        return lateFee;
    }

    public void setLateFee(String lateFee) {
        this.lateFee = lateFee;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public void setTaxTitle(String taxTitle) {
        this.taxTitle = taxTitle;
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

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public void setTotalPostTax(String totalPostTax) {
        this.totalPostTax = totalPostTax;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public void setIsCompulsory(int isCompulsory) {
        this.isCompulsory = isCompulsory;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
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

    public String getFeeUserName() {
        return feeUserName;
    }

    public void setFeeUserName(String feeUserName) {
        this.feeUserName = feeUserName;
    }

    public String getFeeUserSubAccountType() {
        return feeUserSubAccountType;
    }

    public void setFeeUserSubAccountType(String feeUserSubAccountType) {
        this.feeUserSubAccountType = feeUserSubAccountType;
    }

    public String getFeeUserAbb() {
        return feeUserAbb;
    }

    public void setFeeUserAbb(String feeUserAbb) {
        this.feeUserAbb = feeUserAbb;
    }

    public int getFeeUserHasImage() {
        return feeUserHasImage;
    }

    public void setFeeUserHasImage(int feeUserHasImage) {
        this.feeUserHasImage = feeUserHasImage;
    }

    public String getFeeUserImageLink() {
        return feeUserImageLink;
    }

    public void setFeeUserImageLink(String feeUserImageLink) {
        this.feeUserImageLink = feeUserImageLink;
    }

    public String getDateExpiry() {
        return dateExpiry;
    }

    public void setDateExpiry(String dateExpiry) {
        this.dateExpiry = dateExpiry;
    }

    public String getCollectedUserSubAccountType() {
        return collectedUserSubAccountType;
    }

    public void setCollectedUserSubAccountType(String collectedUserSubAccountType) {
        this.collectedUserSubAccountType = collectedUserSubAccountType;
    }

    public int getFeePaidByUserHasImage() {
        return feePaidByUserHasImage;
    }

    public void setFeePaidByUserHasImage(int feePaidByUserHasImage) {
        this.feePaidByUserHasImage = feePaidByUserHasImage;
    }

    public String getFeePaidByUserImageLink() {
        return feePaidByUserImageLink;
    }

    public void setFeePaidByUserImageLink(String feePaidByUserImageLink) {
        this.feePaidByUserImageLink = feePaidByUserImageLink;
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

    public String getCollectedMethod() {
        return collectedMethod;
    }

    public void setCollectedMethod(String collectedMethod) {
        this.collectedMethod = collectedMethod;
    }

    public String getCollectedMethodDetails() {
        return collectedMethodDetails;
    }

    public void setCollectedMethodDetails(String collectedMethodDetails) {
        this.collectedMethodDetails = collectedMethodDetails;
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

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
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

    public String getFeeStudentId() {
        return feeStudentId;
    }

    public void setFeeStudentId(String feeStudentId) {
        this.feeStudentId = feeStudentId;
    }

    public int getFeeAdapterPosition() {
        return feeAdapterPosition;
    }

    public void setFeeAdapterPosition(int feeAdapterPosition) {
        this.feeAdapterPosition = feeAdapterPosition;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }
}