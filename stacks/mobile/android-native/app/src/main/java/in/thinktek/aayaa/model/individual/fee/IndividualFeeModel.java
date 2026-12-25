package in.thinktek.aayaa.model.individual.fee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualFeeModel {
    @SerializedName("1")
    private final int feeId;
    @SerializedName("2")
    private final String feeType;

    @SerializedName("3")
    private final int hasLateFee;
    @SerializedName("4")
    private final String title;
    @SerializedName("5")
    private final String description;
    @SerializedName("6")
    private final double lateFee;
    @SerializedName("7")
    private final double totalPreTax;
    @SerializedName("8")
    private final int isDeleted;

    @SerializedName("9")
    private final double taxRate;
    @SerializedName("a")
    private final String taxTitle;
    @SerializedName("b")
    private final double taxAmount;
    @SerializedName("c")
    private final double totalPostTax;
    @SerializedName("d")
    private final int isLive;
    @SerializedName("e")
    private final int isOverDue;

    @SerializedName("f")
    private final int isCompulsory;
    @SerializedName("g")
    private final String feeStartDate;
    @SerializedName("h")
    private final String feeStartTime;
    @SerializedName("i")
    private final String feeExpiryDate;
    @SerializedName("j")
    private final String feeExpiryTime;

    @SerializedName("k")
    private final int receiverId;
    @SerializedName("l")
    private final String receiverName;
    @SerializedName("m")
    private final int receiverHasImage;
    @SerializedName("n")
    private final String receiverImageLink;
    @SerializedName("o")
    private final String receiverAbb;
    @SerializedName("p")
    private final String receiverUserSubAccountType;
    @SerializedName("q")
    private final String receiverDescription;

    @SerializedName("r")
    private final String createdByUserName;
    @SerializedName("s")
    private final int createdByUserHasImage;
    @SerializedName("t")
    private final String createdByUserImageLink;
    @SerializedName("u")
    private final String createdByUserAbb;
    @SerializedName("v")
    private final String createdByUserSubAccountType;

    @SerializedName("w")
    private final String dateCreated;
    @SerializedName("x")
    private final String dateModified;
    @SerializedName("y")
    private final int isCreator;
    @SerializedName("z")
    private final int isClosed;

    @SerializedName("a1")
    private final String numberOfStudents;
    @SerializedName("a2")
    private final String numberOfPaidStudents;
    @SerializedName("a3")
    private final String numberOfUnPaidStudents;

    public IndividualFeeModel(int feeId, String feeType, int hasLateFee, String title,
                              String description, double lateFee, double totalPreTax,
                              int isDeleted, double taxRate, String taxTitle, double taxAmount,
                              double totalPostTax, int isLive, int isOverDue, int isCompulsory,
                              String feeStartDate, String feeStartTime, String feeExpiryDate,
                              String feeExpiryTime, int receiverId, String receiverName,
                              int receiverHasImage, String receiverImageLink, String receiverAbb,
                              String receiverUserSubAccountType, String receiverDescription,
                              String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                              String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                              String dateModified, int isCreator, int isClosed, String numberOfStudents,
                              String numberOfPaidStudents, String numberOfUnPaidStudents) {
        this.feeId = feeId;
        this.feeType = feeType;
        this.hasLateFee = hasLateFee;
        this.title = title;
        this.description = description;
        this.lateFee = lateFee;
        this.totalPreTax = totalPreTax;
        this.isDeleted = isDeleted;
        this.taxRate = taxRate;
        this.taxTitle = taxTitle;
        this.taxAmount = taxAmount;
        this.totalPostTax = totalPostTax;
        this.isLive = isLive;
        this.isOverDue = isOverDue;
        this.isCompulsory = isCompulsory;
        this.feeStartDate = feeStartDate;
        this.feeStartTime = feeStartTime;
        this.feeExpiryDate = feeExpiryDate;
        this.feeExpiryTime = feeExpiryTime;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.receiverHasImage = receiverHasImage;
        this.receiverImageLink = receiverImageLink;
        this.receiverAbb = receiverAbb;
        this.receiverUserSubAccountType = receiverUserSubAccountType;
        this.receiverDescription = receiverDescription;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
        this.isClosed = isClosed;
        this.numberOfStudents = numberOfStudents;
        this.numberOfPaidStudents = numberOfPaidStudents;
        this.numberOfUnPaidStudents = numberOfUnPaidStudents;
    }

    public int getFeeId() {
        return feeId;
    }

    public String getFeeType() {
        return feeType;
    }

    public int getHasLateFee() {
        return hasLateFee;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getLateFee() {
        return lateFee;
    }

    public double getTotalPreTax() {
        return totalPreTax;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalPostTax() {
        return totalPostTax;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getIsOverDue() {
        return isOverDue;
    }

    public int getIsCompulsory() {
        return isCompulsory;
    }

    public String getFeeStartDate() {
        return feeStartDate;
    }

    public String getFeeStartTime() {
        return feeStartTime;
    }

    public String getFeeExpiryDate() {
        return feeExpiryDate;
    }

    public String getFeeExpiryTime() {
        return feeExpiryTime;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public int getReceiverHasImage() {
        return receiverHasImage;
    }

    public String getReceiverImageLink() {
        return receiverImageLink;
    }

    public String getReceiverAbb() {
        return receiverAbb;
    }

    public String getReceiverUserSubAccountType() {
        return receiverUserSubAccountType;
    }

    public String getReceiverDescription() {
        return receiverDescription;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getNumberOfPaidStudents() {
        return numberOfPaidStudents;
    }

    public String getNumberOfUnPaidStudents() {
        return numberOfUnPaidStudents;
    }
}
