package in.thinktek.aayaa.viewholder.fees.student;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeesStudentPaidAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int feeStudentId;
    private String feeTitle;
    private String feeTotalAmount;
    private String feeBaseAmount;
    private String feeTaxTitle;
    private String feeTaxAmount;
    private String feeDateDue;
    private String feeDatePaid;
    private int feeIsCompulsory;
    private String feeMedium;
    private String feeDescription;
    private String feePaidByUserName;
    private int feePaidByUserHasImage;
    private String feePaidByUserImageLink;
    private String feePaidByUserAbb;
    private String feePaidByUserSubAccountType;
    private String feePaidTimeStamp;
    private String taxRate;
    private int hasLateFee;
    private String lateFee;

    private int rootLayout;
    private int adapterPosition;

    FeesStudentPaidAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeesStudentPaidAbstractModelItem) {
            FeesStudentPaidAbstractModelItem inItem = (FeesStudentPaidAbstractModelItem) inObject;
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

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public void setFeeStudentId(int feeStudentId) {
        this.feeStudentId = feeStudentId;
    }

    String getFeeTitle() {
        return feeTitle;
    }

    public void setFeeTitle(String feeTitle) {
        this.feeTitle = feeTitle;
    }

    public String getFeeTotalAmount() {
        return feeTotalAmount;
    }

    public void setFeeTotalAmount(String feeTotalAmount) {
        this.feeTotalAmount = feeTotalAmount;
    }

    public String getFeeBaseAmount() {
        return feeBaseAmount;
    }

    public void setFeeBaseAmount(String feeBaseAmount) {
        this.feeBaseAmount = feeBaseAmount;
    }

    public String getFeeTaxTitle() {
        return feeTaxTitle;
    }

    public void setFeeTaxTitle(String feeTaxTitle) {
        this.feeTaxTitle = feeTaxTitle;
    }

    public String getFeeTaxAmount() {
        return feeTaxAmount;
    }

    public void setFeeTaxAmount(String feeTaxAmount) {
        this.feeTaxAmount = feeTaxAmount;
    }

    public String getFeeDateDue() {
        return feeDateDue;
    }

    public void setFeeDateDue(String feeDateDue) {
        this.feeDateDue = feeDateDue;
    }

    public String getFeeDatePaid() {
        return feeDatePaid;
    }

    public void setFeeDatePaid(String feeDatePaid) {
        this.feeDatePaid = feeDatePaid;
    }

    public int getFeeIsCompulsory() {
        return feeIsCompulsory;
    }

    public void setFeeIsCompulsory(int feeIsCompulsory) {
        this.feeIsCompulsory = feeIsCompulsory;
    }

    public String getFeeMedium() {
        return feeMedium;
    }

    public void setFeeMedium(String feeMedium) {
        this.feeMedium = feeMedium;
    }

    public String getFeeDescription() {
        return feeDescription;
    }

    public void setFeeDescription(String feeDescription) {
        this.feeDescription = feeDescription;
    }

    public String getFeePaidByUserName() {
        return feePaidByUserName;
    }

    public void setFeePaidByUserName(String feePaidByUserName) {
        this.feePaidByUserName = feePaidByUserName;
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

    public String getFeePaidTimeStamp() {
        return feePaidTimeStamp;
    }

    public void setFeePaidTimeStamp(String feePaidTimeStamp) {
        this.feePaidTimeStamp = feePaidTimeStamp;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(String taxRate) {
        this.taxRate = taxRate;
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
}