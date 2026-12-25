package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowAssignObjectModel {
    @SerializedName("assigns")
    private final List<WorkflowAssignModel> listOfWorkflowAssignModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public WorkflowAssignObjectModel(List<WorkflowAssignModel> listOfWorkflowAssignModel, String errorMessage, boolean error) {
        this.listOfWorkflowAssignModel = listOfWorkflowAssignModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<WorkflowAssignModel> getListOfWorkflowAssignModel() {
        return listOfWorkflowAssignModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
