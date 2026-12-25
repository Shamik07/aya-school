package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SalaryMonthsObjectModel {
    @SerializedName("months")
    private final List<SalaryMonthsModel> listOfSalaryMonthsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SalaryMonthsObjectModel(List<SalaryMonthsModel> listOfSalaryMonthsModel, String errorMessage, boolean error) {
        this.listOfSalaryMonthsModel = listOfSalaryMonthsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SalaryMonthsModel> getListOfSalaryMonthsModel() {
        return listOfSalaryMonthsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
