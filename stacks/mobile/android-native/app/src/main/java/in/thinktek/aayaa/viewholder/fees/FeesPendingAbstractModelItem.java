package in.thinktek.aayaa.viewholder.fees;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeesPendingAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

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
    private int feeState;
    private String dateExpiryTag;
    private String feeUserName;
    private String feeUserSubAccountType;
    private String feeUserAbb;
    private int feeUserHasImage;
    private String feeUserImageLink;
    private String dateExpiry;
    private String dateLive;
    private String dateLiveTag;
    private String studentName;
    private String studentAbb;
    private String studentUserSubAccountType;
    private int studentHasImage;
    private String studentImageLink;
    private int feeStudentId;
    private String receiverUpiId;
    private String gstin;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    FeesPendingAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeesPendingAbstractModelItem) {
            FeesPendingAbstractModelItem inItem = (FeesPendingAbstractModelItem) inObject;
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

    public int getFeeState() {
        return feeState;
    }

    public void setFeeState(int feeState) {
        this.feeState = feeState;
    }

    public String getDateExpiryTag() {
        return dateExpiryTag;
    }

    public void setDateExpiryTag(String dateExpiryTag) {
        this.dateExpiryTag = dateExpiryTag;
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

    public String getDateLive() {
        return dateLive;
    }

    public void setDateLive(String dateLive) {
        this.dateLive = dateLive;
    }

    public String getDateLiveTag() {
        return dateLiveTag;
    }

    public void setDateLiveTag(String dateLiveTag) {
        this.dateLiveTag = dateLiveTag;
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

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public void setFeeStudentId(int feeStudentId) {
        this.feeStudentId = feeStudentId;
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

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }

    public void setReceiverUpiId(String receiverUpiId) {
        this.receiverUpiId = receiverUpiId;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }
}