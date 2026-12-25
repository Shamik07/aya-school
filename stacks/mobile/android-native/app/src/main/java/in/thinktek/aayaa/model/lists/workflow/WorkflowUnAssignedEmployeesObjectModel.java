package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowUnAssignedEmployeesObjectModel {
    @SerializedName("employees")
    private final List<WorkflowUnAssignedEmployeesModel> listOfWorkflowUnAssignedEmployeesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public WorkflowUnAssignedEmployeesObjectModel(List<WorkflowUnAssignedEmployeesModel> listOfWorkflowUnAssignedEmployeesModel, String errorMessage, boolean error) {
        this.listOfWorkflowUnAssignedEmployeesModel = listOfWorkflowUnAssignedEmployeesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<WorkflowUnAssignedEmployeesModel> getListOfWorkflowUnAssignedEmployeesModel() {
        return listOfWorkflowUnAssignedEmployeesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
