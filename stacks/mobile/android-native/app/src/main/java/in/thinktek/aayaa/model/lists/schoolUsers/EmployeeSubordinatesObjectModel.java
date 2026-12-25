package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeeSubordinatesObjectModel {
    @SerializedName("employee_subordinates")
    private final List<EmployeeSubordinatesModel> listOfEmployeeSubordinatesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EmployeeSubordinatesObjectModel(List<EmployeeSubordinatesModel> listOfEmployeeSubordinatesModel, String errorMessage, boolean error) {
        this.listOfEmployeeSubordinatesModel = listOfEmployeeSubordinatesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EmployeeSubordinatesModel> getListOfEmployeeSubordinatesModel() {
        return listOfEmployeeSubordinatesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
