package in.thinktek.aayaa.model.lists.fees.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesStudentPaidModel {
    @SerializedName("1")
    private final int feeStudentId;
    @SerializedName("2")
    private final String feeTitle;
    @SerializedName("3")
    private final String feeTotalAmount;
    @SerializedName("4")
    private final String feeBaseAmount;
    @SerializedName("5")
    private final String feeTaxTitle;
    @SerializedName("6")
    private final String feeTaxAmount;
    @SerializedName("7")
    private final String feeDateDue;
    @SerializedName("8")
    private final String feeDatePaid;
    @SerializedName("9")
    private final int feeIsCompulsory;
    @SerializedName("a")
    private final String feePaidByUserName;
    @SerializedName("b")
    private final String feeMedium;
    @SerializedName("c")
    private final String feeDescription;
    @SerializedName("d")
    private final int feePaidByUserHasImage;
    @SerializedName("e")
    private final String feePaidByUserImageLink;
    @SerializedName("f")
    private final String feePaidByUserAbb;
    @SerializedName("g")
    private final String feePaidByUserUserAccountType;
    @SerializedName("h")
    private final String feePaidTimeStamp;
    @SerializedName("i")
    private final String taxRate;
    @SerializedName("j")
    private final int hasLateFee;
    @SerializedName("k")
    private final String lateFee;

    public FeesStudentPaidModel(int feeStudentId, String feeTitle, String feeTotalAmount,
                                String feeBaseAmount, String feeTaxTitle, String feeTaxAmount,
                                String feeDateDue, String feeDatePaid, int feeIsCompulsory,
                                String feePaidByUserName, String feeMedium, String feeDescription,
                                int feePaidByUserHasImage, String feePaidByUserImageLink,
                                String feePaidByUserAbb, String feePaidByUserUserAccountType,
                                String feePaidTimeStamp, String taxRate, int hasLateFee,
                                String lateFee) {
        this.feeStudentId = feeStudentId;
        this.feeTitle = feeTitle;
        this.feeTotalAmount = feeTotalAmount;
        this.feeBaseAmount = feeBaseAmount;
        this.feeTaxTitle = feeTaxTitle;
        this.feeTaxAmount = feeTaxAmount;
        this.feeDateDue = feeDateDue;
        this.feeDatePaid = feeDatePaid;
        this.feeIsCompulsory = feeIsCompulsory;
        this.feePaidByUserName = feePaidByUserName;
        this.feeMedium = feeMedium;
        this.feeDescription = feeDescription;
        this.feePaidByUserHasImage = feePaidByUserHasImage;
        this.feePaidByUserImageLink = feePaidByUserImageLink;
        this.feePaidByUserAbb = feePaidByUserAbb;
        this.feePaidByUserUserAccountType = feePaidByUserUserAccountType;
        this.feePaidTimeStamp = feePaidTimeStamp;
        this.taxRate = taxRate;
        this.hasLateFee = hasLateFee;
        this.lateFee = lateFee;
    }

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public String getFeeTitle() {
        return feeTitle;
    }

    public String getFeeTotalAmount() {
        return feeTotalAmount;
    }

    public String getFeeBaseAmount() {
        return feeBaseAmount;
    }

    public String getFeeTaxTitle() {
        return feeTaxTitle;
    }

    public String getFeeTaxAmount() {
        return feeTaxAmount;
    }

    public String getFeeDateDue() {
        return feeDateDue;
    }

    public String getFeeDatePaid() {
        return feeDatePaid;
    }

    public int getFeeIsCompulsory() {
        return feeIsCompulsory;
    }

    public String getFeePaidByUserName() {
        return feePaidByUserName;
    }

    public String getFeeMedium() {
        return feeMedium;
    }

    public String getFeeDescription() {
        return feeDescription;
    }

    public int getFeePaidByUserHasImage() {
        return feePaidByUserHasImage;
    }

    public String getFeePaidByUserImageLink() {
        return feePaidByUserImageLink;
    }

    public String getFeePaidByUserAbb() {
        return feePaidByUserAbb;
    }

    public String getFeePaidByUserUserAccountType() {
        return feePaidByUserUserAccountType;
    }

    public String getFeePaidTimeStamp() {
        return feePaidTimeStamp;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public String getLateFee() {
        return lateFee;
    }
}