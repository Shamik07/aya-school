package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesStudentsModel {
    @SerializedName("1")
    public int feeStudentId;
    @SerializedName("2")
    public String studentName;
    @SerializedName("3")
    public String studentAbb;
    @SerializedName("4")
    public int studentHasImage;
    @SerializedName("5")
    public String studentImageLink;
    @SerializedName("6")
    public String studentUserSubAccountType;
    @SerializedName("7")
    public String studentRollNumber;
    @SerializedName("8")
    public int isPaid;
    @SerializedName("9")
    public double amountPaid;
    @SerializedName("a")
    public int lateFeeApplied;
    @SerializedName("b")
    public double lateFee;
    @SerializedName("c")
    public String collectedMethod;
    @SerializedName("d")
    public String feePaidByUserName;
    @SerializedName("e")
    public String feePaidByUserAbb;
    @SerializedName("f")
    public String feePaidByUserSubAccountType;
    @SerializedName("g")
    public String feePaidByUserImageLink;
    @SerializedName("h")
    public int feePaidByUserHasImage;
    @SerializedName("i")
    public String feePaidTimeStamp;
    @SerializedName("j")
    public String datePaid;
    @SerializedName("k")
    public int isOverDue;

    @SerializedName("l")
    public String feeTitle;
    @SerializedName("m")
    public int canRemove;
    @SerializedName("n")
    public int isCompulsory;
    @SerializedName("o")
    public String totalPreTax;
    @SerializedName("p")
    public String taxRate;
    @SerializedName("q")
    public String taxAmount;
    @SerializedName("r")
    public String taxTitle;

    @SerializedName("s")
    public String dateExpiryTag;
    @SerializedName("t")
    public String dateExpiryDate;

    @SerializedName("u")
    private final String receiverUpiId;
    @SerializedName("v")
    private final String gstin;

    public FeesStudentsModel(int feeStudentId, String studentName, String studentAbb,
                             int studentHasImage, String studentImageLink,
                             String studentUserSubAccountType, String studentRollNumber,
                             int isPaid, double amountPaid, int lateFeeApplied, double lateFee,
                             String collectedMethod, String feePaidByUserName, String feePaidByUserAbb,
                             String feePaidByUserSubAccountType, String feePaidByUserImageLink,
                             int feePaidByUserHasImage, String feePaidTimeStamp, String datePaid,
                             int isOverDue, String feeTitle, int canRemove, int isCompulsory,
                             String totalPreTax, String taxRate, String taxAmount,
                             String taxTitle,String dateExpiryTag,String dateExpiryDate,
                             String receiverUpiId,String gstin) {
        this.feeStudentId = feeStudentId;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentRollNumber = studentRollNumber;
        this.isPaid = isPaid;
        this.amountPaid = amountPaid;
        this.lateFeeApplied = lateFeeApplied;
        this.lateFee = lateFee;
        this.collectedMethod = collectedMethod;
        this.feePaidByUserName = feePaidByUserName;
        this.feePaidByUserAbb = feePaidByUserAbb;
        this.feePaidByUserSubAccountType = feePaidByUserSubAccountType;
        this.feePaidByUserImageLink = feePaidByUserImageLink;
        this.feePaidByUserHasImage = feePaidByUserHasImage;
        this.feePaidTimeStamp = feePaidTimeStamp;
        this.datePaid = datePaid;
        this.isOverDue = isOverDue;
        this.feeTitle = feeTitle;
        this.canRemove = canRemove;
        this.isCompulsory = isCompulsory;
        this.totalPreTax = totalPreTax;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.taxTitle = taxTitle;
        this.dateExpiryTag = dateExpiryTag;
        this.dateExpiryDate = dateExpiryDate;
        this.receiverUpiId = receiverUpiId;
        this.gstin = gstin;
    }

    public int getFeeStudentId() {
        return feeStudentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public int getIsPaid() {
        return isPaid;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public int getLateFeeApplied() {
        return lateFeeApplied;
    }

    public double getLateFee() {
        return lateFee;
    }

    public String getCollectedMethod() {
        return collectedMethod;
    }

    public String getFeePaidByUserName() {
        return feePaidByUserName;
    }

    public String getFeePaidByUserAbb() {
        return feePaidByUserAbb;
    }

    public String getFeePaidByUserSubAccountType() {
        return feePaidByUserSubAccountType;
    }

    public String getFeePaidByUserImageLink() {
        return feePaidByUserImageLink;
    }

    public int getFeePaidByUserHasImage() {
        return feePaidByUserHasImage;
    }

    public String getFeePaidTimeStamp() {
        return feePaidTimeStamp;
    }

    public String getDatePaid() {
        return datePaid;
    }

    public int getIsOverDue() {
        return isOverDue;
    }

    public String getFeeTitle() {
        return feeTitle;
    }

    public int getCanRemove() {
        return canRemove;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public String getTotalPreTax() {
        return totalPreTax;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public String getTaxAmount() {
        return taxAmount;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public String getDateExpiryTag() {
        return dateExpiryTag;
    }

    public String getDateExpiryDate() {
        return dateExpiryDate;
    }

    public String getReceiverUpiId() {
        return receiverUpiId;
    }

    public String getGstin() {
        return gstin;
    }
}