package in.thinktek.aayaa.model.lists.schoolStructure.division;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class DivisionMonitorsObjectModel {
    @SerializedName("division_monitors")
    private final List<DivisionMonitorsModel> listOfDivisionMonitorsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public DivisionMonitorsObjectModel(List<DivisionMonitorsModel> listOfDivisionMonitorsModel, String errorMessage, boolean error) {
        this.listOfDivisionMonitorsModel = listOfDivisionMonitorsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<DivisionMonitorsModel> getListOfDivisionMonitorsModel() {
        return listOfDivisionMonitorsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
