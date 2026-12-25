package in.thinktek.aayaa.viewholder.fees;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeesListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private int feeId;
    private String title;
    private String description;
    private double totalPreTax;
    private int hasLateFee;
    private double lateFee;
    private String taxTitle;

    private double taxRate;
    private double taxAmount;
    private double totalPostTax;
    private int isCompulsory;

    private String feeType;
    private int numberOfStudents;
    private int numberOfPaidStudents;

    private String feeForUser;
    private String feeUserSubAccountType;
    private String feeUserAbb;
    private int feeUserHasImage;
    private String feeUserImageLink;

    private String timeTag;
    private String dateLive;
    private String dateExpiry;
    private int feeState;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    FeesListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeesListAbstractModelItem) {
            FeesListAbstractModelItem inItem = (FeesListAbstractModelItem) inObject;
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

    public int getFeeId() {
        return feeId;
    }

    public void setFeeId(int feeId) {
        this.feeId = feeId;
    }

    public double getTotalPreTax() {
        return totalPreTax;
    }

    public void setTotalPreTax(double totalPreTax) {
        this.totalPreTax = totalPreTax;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public void setHasLateFee(int hasLateFee) {
        this.hasLateFee = hasLateFee;
    }

    public double getLateFee() {
        return lateFee;
    }

    public void setLateFee(double lateFee) {
        this.lateFee = lateFee;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public void setTaxTitle(String taxTitle) {
        this.taxTitle = taxTitle;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(double taxRate) {
        this.taxRate = taxRate;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getTotalPostTax() {
        return totalPostTax;
    }

    public void setTotalPostTax(double totalPostTax) {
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

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public int getNumberOfPaidStudents() {
        return numberOfPaidStudents;
    }

    public void setNumberOfPaidStudents(int numberOfPaidStudents) {
        this.numberOfPaidStudents = numberOfPaidStudents;
    }

    public String getFeeForUser() {
        return feeForUser;
    }

    public void setFeeForUser(String feeForUser) {
        this.feeForUser = feeForUser;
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

    public String getTimeTag() {
        return timeTag;
    }

    public void setTimeTag(String timeTag) {
        this.timeTag = timeTag;
    }

    public String getDateLive() {
        return dateLive;
    }

    public void setDateLive(String dateLive) {
        this.dateLive = dateLive;
    }

    public String getDateExpiry() {
        return dateExpiry;
    }

    public void setDateExpiry(String dateExpiry) {
        this.dateExpiry = dateExpiry;
    }

    public int getFeeState() {
        return feeState;
    }

    public void setFeeState(int feeState) {
        this.feeState = feeState;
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
}