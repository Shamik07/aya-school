package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignPlanPeopleListObjectModel {
    @SerializedName("people")
    private final List<AssignPlanPeopleListModel> listOfAssignPlanPeopleListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AssignPlanPeopleListObjectModel(List<AssignPlanPeopleListModel> listOfAssignPlanPeopleListModel,
                                           String errorMessage, boolean error) {
        this.listOfAssignPlanPeopleListModel = listOfAssignPlanPeopleListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AssignPlanPeopleListModel> getListOfAssignPlanPeopleListModel() {
        return listOfAssignPlanPeopleListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
