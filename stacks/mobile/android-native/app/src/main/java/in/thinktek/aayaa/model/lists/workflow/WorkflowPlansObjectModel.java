package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowPlansObjectModel {
    @SerializedName("plans")
    private final List<WorkflowPlansModel> listOfWorkflowPlansModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public WorkflowPlansObjectModel(List<WorkflowPlansModel> listOfWorkflowPlansModel, String errorMessage, boolean error) {
        this.listOfWorkflowPlansModel = listOfWorkflowPlansModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<WorkflowPlansModel> getListOfWorkflowPlansModel() {
        return listOfWorkflowPlansModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
