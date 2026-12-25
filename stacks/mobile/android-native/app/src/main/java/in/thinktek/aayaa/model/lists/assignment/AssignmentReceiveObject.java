package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentReceiveObject {
    @SerializedName("assignments")
    private final List<AssignmentReceiveModel> listOfAssignmentReceiveModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AssignmentReceiveObject(List<AssignmentReceiveModel> listOfAssignmentReceiveModel, String errorMessage, boolean error) {
        this.listOfAssignmentReceiveModel = listOfAssignmentReceiveModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AssignmentReceiveModel> getListOfAssignmentReceiveModel() {
        return listOfAssignmentReceiveModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
