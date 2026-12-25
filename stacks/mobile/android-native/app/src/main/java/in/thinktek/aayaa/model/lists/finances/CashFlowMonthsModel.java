package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 27-09-2017.
 */

public class CashFlowMonthsModel {
    @SerializedName("1")
    private final int cashFlowMonthlyId;
    @SerializedName("2")
    private final String forTheMonthOf;
    @SerializedName("3")
    private final double earnings;
    @SerializedName("4")
    private final double deductions;
    @SerializedName("5")
    private final String forTheMonthOfAbb;
    @SerializedName("6")
    private final List<CashFlowMonthHeadersModel> listOfCashFlowMonthEarningsHeadersModel;
    @SerializedName("7")
    private final List<CashFlowMonthHeadersModel> listOfCashFlowMonthDeductionsHeadersModel;

    public CashFlowMonthsModel(int cashFlowMonthlyId, String forTheMonthOf,
                               double earnings, double deductions, String forTheMonthOfAbb,
                               List<CashFlowMonthHeadersModel> listOfCashFlowMonthEarningsHeadersModel,
                               List<CashFlowMonthHeadersModel> listOfCashFlowMonthDeductionsHeadersModel) {
        this.cashFlowMonthlyId = cashFlowMonthlyId;
        this.forTheMonthOf = forTheMonthOf;
        this.earnings = earnings;
        this.deductions = deductions;
        this.forTheMonthOfAbb = forTheMonthOfAbb;
        this.listOfCashFlowMonthEarningsHeadersModel = listOfCashFlowMonthEarningsHeadersModel;
        this.listOfCashFlowMonthDeductionsHeadersModel = listOfCashFlowMonthDeductionsHeadersModel;
    }

    public int getCashFlowMonthlyId() {
        return cashFlowMonthlyId;
    }

    public String getForTheMonthOf() {
        return forTheMonthOf;
    }

    public double getEarnings() {
        return earnings;
    }

    public double getDeductions() {
        return deductions;
    }

    public String getForTheMonthOfAbb() {
        return forTheMonthOfAbb;
    }

    public List<CashFlowMonthHeadersModel> getListOfCashFlowMonthEarningsHeadersModel() {
        return listOfCashFlowMonthEarningsHeadersModel;
    }

    public List<CashFlowMonthHeadersModel> getListOfCashFlowMonthDeductionsHeadersModel() {
        return listOfCashFlowMonthDeductionsHeadersModel;
    }
}
