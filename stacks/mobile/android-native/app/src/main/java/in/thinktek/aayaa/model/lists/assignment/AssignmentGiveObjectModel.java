package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentGiveObjectModel {
    @SerializedName("assignments")
    private final List<AssignmentGiveModel> listOfAssignmentGiveModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AssignmentGiveObjectModel(List<AssignmentGiveModel> listOfAssignmentGiveModel, String errorMessage, boolean error) {
        this.listOfAssignmentGiveModel = listOfAssignmentGiveModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AssignmentGiveModel> getListOfAssignmentGiveModel() {
        return listOfAssignmentGiveModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
