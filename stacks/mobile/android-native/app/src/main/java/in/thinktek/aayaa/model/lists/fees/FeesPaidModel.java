package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesPaidModel {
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
    private final String feePaidTimeStamp;
    @SerializedName("d")
    private final String datePaid;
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
    private final String collectedUserSubAccountType;
    @SerializedName("l")
    private final int feePaidByUserHasImage;
    @SerializedName("m")
    private final String feePaidByUserImageLink;
    @SerializedName("n")
    private final String feePaidByUserName;
    @SerializedName("o")
    private final String feePaidByUserAbb;
    @SerializedName("p")
    private final String collectedMethod;
    @SerializedName("q")
    private final String collectedMethodDetails;
    @SerializedName("r")
    private final String studentName;
    @SerializedName("s")
    private final String studentAbb;
    @SerializedName("t")
    private final String studentUserSubAccountType;
    @SerializedName("u")
    private final int studentHasImage;
    @SerializedName("v")
    private final String studentImageLink;
    @SerializedName("w")
    private final String feeStudentId;

    public FeesPaidModel(String title, String description, String totalPreTax,
                         int hasLateFee, String lateFee, String taxTitle,
                         String taxRate, String taxAmount, String totalPostTax,
                         int isCompulsory, String feeType, String feePaidTimeStamp,
                         String datePaid, String feeUserName, String feeUserSubAccountType,
                         String feeUserAbb, int feeUserHasImage, String feeUserImageLink,
                         String dateExpiry, String collectedUserSubAccountType,
                         int feePaidByUserHasImage, String feePaidByUserImageLink,
                         String feePaidByUserName, String feePaidByUserAbb,
                         String collectedMethod, String collectedMethodDetails,
                         String studentName, String studentAbb,
                         String studentUserSubAccountType, int studentHasImage,
                         String studentImageLink, String feeStudentId) {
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
        this.feePaidTimeStamp = feePaidTimeStamp;
        this.datePaid = datePaid;
        this.feeUserName = feeUserName;
        this.feeUserSubAccountType = feeUserSubAccountType;
        this.feeUserAbb = feeUserAbb;
        this.feeUserHasImage = feeUserHasImage;
        this.feeUserImageLink = feeUserImageLink;
        this.dateExpiry = dateExpiry;
        this.collectedUserSubAccountType = collectedUserSubAccountType;
        this.feePaidByUserHasImage = feePaidByUserHasImage;
        this.feePaidByUserImageLink = feePaidByUserImageLink;
        this.feePaidByUserName = feePaidByUserName;
        this.feePaidByUserAbb = feePaidByUserAbb;
        this.collectedMethod = collectedMethod;
        this.collectedMethodDetails = collectedMethodDetails;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.feeStudentId = feeStudentId;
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

    public String getFeePaidTimeStamp() {
        return feePaidTimeStamp;
    }

    public String getDatePaid() {
        return datePaid;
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

    public String getCollectedUserSubAccountType() {
        return collectedUserSubAccountType;
    }

    public int getFeePaidByUserHasImage() {
        return feePaidByUserHasImage;
    }

    public String getFeePaidByUserImageLink() {
        return feePaidByUserImageLink;
    }

    public String getFeePaidByUserName() {
        return feePaidByUserName;
    }

    public String getFeePaidByUserAbb() {
        return feePaidByUserAbb;
    }

    public String getCollectedMethod() {
        return collectedMethod;
    }

    public String getCollectedMethodDetails() {
        return collectedMethodDetails;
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

    public String getFeeStudentId() {
        return feeStudentId;
    }
}