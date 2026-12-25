package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsMainObjectModel {
    @SerializedName("assignment_list_students")
    private final AssignmentListOfStudentsObjectModel assignmentListOfStudentsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AssignmentListOfStudentsMainObjectModel(AssignmentListOfStudentsObjectModel assignmentListOfStudentsObjectModel, String errorMessage, boolean error) {
        this.assignmentListOfStudentsObjectModel = assignmentListOfStudentsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AssignmentListOfStudentsObjectModel getAssignmentListOfStudentsObjectModel() {
        return assignmentListOfStudentsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
