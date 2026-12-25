package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesPendingModel {
    @SerializedName("1")
    private final String title;
    @SerializedName("2")
    private final String description;
    @SerializedName("3")
    private final String totalPreTax;
    @SerializedName("4")
    private final int hasLateFee;
    @SerializedName("5")
    private final String lateFee;
    @SerializedName("6")
    private final String taxTitle;
    @SerializedName("7")
    private final String taxRate;
    @SerializedName("8")
    private final String taxAmount;
    @SerializedName("9")
    private final String totalPostTax;
    @SerializedName("a")
    private final int isCompulsory;
    @SerializedName("b")
    private final String feeType;
    @SerializedName("c")
    private final int feeState;
    @SerializedName("d")
    private final String dateExpiryTag;
    @SerializedName("e")
    private final String feeUserName;
    @SerializedName("f")
    private final String feeUserSubAccountType;
    @SerializedName("g")
    private final String feeUserAbb;
    @SerializedName("h")
    private final int feeUserHasImage;
    @SerializedName("i")
    private final String feeUserImageLink;
    @SerializedName("j")
    private final String dateExpiry;
    @SerializedName("k")
    private final String dateLive;
    @SerializedName("l")
    private final String dateLiveTag;
    @SerializedName("m")
    private final String studentName;
    @SerializedName("n")
    private final String studentAbb;
    @SerializedName("o")
    private final String studentUserSubAccountType;
    @SerializedName("p")
    private final int studentHasImage;
    @SerializedName("q")
    private final String studentImageLink;
    @SerializedName("r")
    private final int feeStudentId;

    @SerializedName("s")
    private final String receiverUpiId;
    @SerializedName("t")
    private final String gstin;

    public FeesPendingModel(String title, String description, String totalPreTax, 
                            int hasLateFee, String lateFee, String taxTitle, 
                            String taxRate, String taxAmount, String totalPostTax, 
                            int isCompulsory, String feeType, int feeState, 
                            String dateExpiryTag, String feeUserName, 
                            String feeUserSubAccountType, String feeUserAbb, 
                            int feeUserHasImage, String feeUserImageLink, String dateExpiry, 
                            String dateLive, String dateLiveTag, String studentName,
                            String studentAbb, String studentUserSubAccountType,
                            int studentHasImage, String studentImageLink, 
                            int feeStudentId, String receiverUpiId, String gstin) {
        this.title = title;
        this.description = description;
        this.totalPreTax = totalPreTax;
        this.hasLateFee = hasLateFee;
        this.lateFee = lateFee;
        this.taxTitle = taxTitle;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.totalPostTax = totalPostTax;
        this.isCompulsory = isCompulsory;
        this.feeType = feeType;
        this.feeState = feeState;
        this.dateExpiryTag = dateExpiryTag;
        this.feeUserName = feeUserName;
        this.feeUserSubAccountType = feeUserSubAccountType;
        this.feeUserAbb = feeUserAbb;
        this.feeUserHasImage = feeUserHasImage;
        this.feeUserImageLink = feeUserImageLink;
        this.dateExpiry = dateExpiry;
        this.dateLive = dateLive;
        this.dateLiveTag = dateLiveTag;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.feeStudentId = feeStudentId;
        this.receiverUpiId = receiverUpiId;
        this.gstin = gstin;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTotalPreTax() {
        return totalPreTax;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public String getLateFee() {
        return lateFee;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public String getTaxAmount() {
        return taxAmount;
    }

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public String getFeeType() {
        return feeType;
    }

    public int getFeeState() {
        return feeState;
    }

    public String getDateExpiryTag() {
        return dateExpiryTag;
    }

    public String getFeeUserName() {
        return feeUserName;
    }

    public String getFeeUserSubAccountType() {
        return feeUserSubAccountType;
    }

    public String getFeeUserAbb() {
        return feeUserAbb;
    }

    public int getFeeUserHasImage() {
        return feeUserHasImage;
    }

    public String getFeeUserImageLink() {
        return feeUserImageLink;
    }

    public String getDateExpiry() {
        return dateExpiry;
    }

    public String getDateLive() {
        return dateLive;
    }

    public String getDateLiveTag() {
        return dateLiveTag;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }
}