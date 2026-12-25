package in.thinktek.aayaa.model.lists.finances;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SalaryObjectModel {
    @SerializedName("salaries")
    private final List<SalaryModel> listOfSalaryModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SalaryObjectModel(List<SalaryModel> listOfSalaryModel, String errorMessage, boolean error) {
        this.listOfSalaryModel = listOfSalaryModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SalaryModel> getListOfSalaryModel() {
        return listOfSalaryModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
