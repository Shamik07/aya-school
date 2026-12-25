package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class CashFlowObjectModel {
    @SerializedName("cash_flow")
    private final List<CashFlowModel> listOfCashFlowModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public CashFlowObjectModel(List<CashFlowModel> listOfCashFlowModels,
                               String errorMessage, boolean error) {
        this.listOfCashFlowModels = listOfCashFlowModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<CashFlowModel> getListOfCashFlowModels() {
        return listOfCashFlowModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
