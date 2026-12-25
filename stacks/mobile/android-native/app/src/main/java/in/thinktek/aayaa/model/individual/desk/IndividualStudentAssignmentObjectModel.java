package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualStudentAssignmentObjectModel {
    @SerializedName("individual_student_assignment")
    private final IndividualStudentAssignmentModel individualStudentAssignmentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualStudentAssignmentObjectModel(IndividualStudentAssignmentModel individualStudentAssignmentModel, String errorMessage, boolean error) {
        this.individualStudentAssignmentModel = individualStudentAssignmentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualStudentAssignmentModel getIndividualStudentAssignmentModel() {
        return individualStudentAssignmentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
