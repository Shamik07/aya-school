package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignPlanStepsListObjectModel {
    @SerializedName("steps")
    private final List<AssignPlanStepsListModel> listOfAssignPlanStepsListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AssignPlanStepsListObjectModel(List<AssignPlanStepsListModel> listOfAssignPlanStepsListModel,
                                          String errorMessage, boolean error) {
        this.listOfAssignPlanStepsListModel = listOfAssignPlanStepsListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AssignPlanStepsListModel> getListOfAssignPlanStepsListModel() {
        return listOfAssignPlanStepsListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
