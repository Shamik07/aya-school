package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class CashFlowModel {
    @SerializedName("1")
    private final int cashFlowId;

    @SerializedName("2")
    private final int isIncome;
    @SerializedName("3")
    private final String type;
    @SerializedName("4")
    private final double amount;
    @SerializedName("5")
    private final String cashFlowTitle;

    @SerializedName("6")
    private final String createdByUserName;
    @SerializedName("7")
    private final int createdByUserHasImage;
    @SerializedName("8")
    private final String createdByUserImageLink;
    @SerializedName("9")
    private final String createdByUserAbb;
    @SerializedName("a")
    private final String createdByUserSubAccountType;
    @SerializedName("b")
    private final String dateCreated;

    public CashFlowModel(int cashFlowId, int isIncome, String type, double amount,
                         String cashFlowTitle, String createdByUserName,
                         int createdByUserHasImage, String createdByUserImageLink,
                         String createdByUserAbb, String createdByUserSubAccountType,
                         String dateCreated) {
        this.cashFlowId = cashFlowId;
        this.isIncome = isIncome;
        this.type = type;
        this.amount = amount;
        this.cashFlowTitle = cashFlowTitle;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
    }

    public int getCashFlowId() {
        return cashFlowId;
    }

    public int getIsIncome() {
        return isIncome;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getCashFlowTitle() {
        return cashFlowTitle;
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
}
