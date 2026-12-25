package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class CashFlowMonthHeadersModel {
    @SerializedName("1")
    private final String type;
    @SerializedName("2")
    private final double totalCashFlow;

    public CashFlowMonthHeadersModel(String type, double totalCashFlow) {
        this.type = type;
        this.totalCashFlow = totalCashFlow;
    }

    public String getType() {
        return type;
    }

    public double getTotalCashFlow() {
        return totalCashFlow;
    }
}
