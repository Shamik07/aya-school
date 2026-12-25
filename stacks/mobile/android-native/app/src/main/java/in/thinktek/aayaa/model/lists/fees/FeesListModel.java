package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesListModel {
    @SerializedName("1")
    private final String title;
    @SerializedName("2")
    private final String description;
    @SerializedName("3")
    private final double totalPreTax;
    @SerializedName("4")
    private final int hasLateFee;
    @SerializedName("5")
    private final double lateFee;
    @SerializedName("6")
    private final String taxTitle;

    @SerializedName("7")
    private final double taxRate;
    @SerializedName("8")
    private final double taxAmount;
    @SerializedName("9")
    private final double totalPostTax;
    @SerializedName("a")
    private final int isCompulsory;

    @SerializedName("b")
    private final String feeType;
    @SerializedName("c")
    private final int numberOfStudents;
    @SerializedName("d")
    private final int numberOfPaidStudents;

    @SerializedName("e")
    private final String feeForUser;
    @SerializedName("f")
    private final String feeUserSubAccountType;
    @SerializedName("g")
    private final String feeUserAbb;
    @SerializedName("h")
    private final int feeUserHasImage;
    @SerializedName("i")
    private final String feeUserImageLink;

    @SerializedName("j")
    private final String timeTag;
    @SerializedName("k")
    private final String dateLive;
    @SerializedName("l")
    private final String dateExpiry;
    @SerializedName("m")
    private final int feeState;
    @SerializedName("n")
    private final int feeId;

    public FeesListModel(String title, String description, double totalPreTax,
                         int hasLateFee, double lateFee, String taxTitle,
                         double taxRate, double taxAmount, double totalPostTax,
                         int isCompulsory, String feeType, int numberOfStudents,
                         int numberOfPaidStudents, String feeForUser,
                         String feeUserSubAccountType, String feeUserAbb,
                         int feeUserHasImage, String feeUserImageLink,
                         String timeTag, String dateLive, String dateExpiry,
                         int feeState, int feeId) {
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
        this.numberOfStudents = numberOfStudents;
        this.numberOfPaidStudents = numberOfPaidStudents;
        this.feeForUser = feeForUser;
        this.feeUserSubAccountType = feeUserSubAccountType;
        this.feeUserAbb = feeUserAbb;
        this.feeUserHasImage = feeUserHasImage;
        this.feeUserImageLink = feeUserImageLink;
        this.timeTag = timeTag;
        this.dateLive = dateLive;
        this.dateExpiry = dateExpiry;
        this.feeState = feeState;
        this.feeId = feeId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getTotalPreTax() {
        return totalPreTax;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public double getLateFee() {
        return lateFee;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalPostTax() {
        return totalPostTax;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public String getFeeType() {
        return feeType;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public int getNumberOfPaidStudents() {
        return numberOfPaidStudents;
    }

    public String getFeeForUser() {
        return feeForUser;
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

    public String getTimeTag() {
        return timeTag;
    }

    public String getDateLive() {
        return dateLive;
    }

    public String getDateExpiry() {
        return dateExpiry;
    }

    public int getFeeState() {
        return feeState;
    }

    public int getFeeId() {
        return feeId;
    }
}

