package in.thinktek.aayaa.viewholder.finance;

import java.util.List;
import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.finances.CashFlowMonthHeadersModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class CashFlowMonthsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private int cashFlowMonthlyId;
    private String forTheMonthOf;
    private double earnings;
    private double deductions;
    private String forTheMonthOfAbb;
    private List<CashFlowMonthHeadersModel> listOfCashFlowMonthEarningsHeadersModel;
    private List<CashFlowMonthHeadersModel> listOfCashFlowMonthDeductionsHeadersModel;

    CashFlowMonthsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof CashFlowMonthsAbstractModelItem) {
            CashFlowMonthsAbstractModelItem inItem = (CashFlowMonthsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getCashFlowMonthlyId() {
        return cashFlowMonthlyId;
    }

    public void setCashFlowMonthlyId(int cashFlowMonthlyId) {
        this.cashFlowMonthlyId = cashFlowMonthlyId;
    }

    public String getForTheMonthOf() {
        return forTheMonthOf;
    }

    public void setForTheMonthOf(String forTheMonthOf) {
        this.forTheMonthOf = forTheMonthOf;
    }

    public double getEarnings() {
        return earnings;
    }

    public void setEarnings(double earnings) {
        this.earnings = earnings;
    }

    public double getDeductions() {
        return deductions;
    }

    public void setDeductions(double deductions) {
        this.deductions = deductions;
    }

    public String getForTheMonthOfAbb() {
        return forTheMonthOfAbb;
    }

    public void setForTheMonthOfAbb(String forTheMonthOfAbb) {
        this.forTheMonthOfAbb = forTheMonthOfAbb;
    }

    public List<CashFlowMonthHeadersModel> getListOfCashFlowMonthEarningsHeadersModel() {
        return listOfCashFlowMonthEarningsHeadersModel;
    }

    public void setListOfCashFlowMonthEarningsHeadersModel(List<CashFlowMonthHeadersModel> listOfCashFlowMonthEarningsHeadersModel) {
        this.listOfCashFlowMonthEarningsHeadersModel = listOfCashFlowMonthEarningsHeadersModel;
    }

    public List<CashFlowMonthHeadersModel> getListOfCashFlowMonthDeductionsHeadersModel() {
        return listOfCashFlowMonthDeductionsHeadersModel;
    }

    public void setListOfCashFlowMonthDeductionsHeadersModel(List<CashFlowMonthHeadersModel> listOfCashFlowMonthDeductionsHeadersModel) {
        this.listOfCashFlowMonthDeductionsHeadersModel = listOfCashFlowMonthDeductionsHeadersModel;
    }
}