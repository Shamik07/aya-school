package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualStudentObjectModel {
    @SerializedName("individual_student")
    private final IndividualStudentModel individualStudentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualStudentObjectModel(IndividualStudentModel individualStudentModel, String errorMessage, boolean error) {
        this.individualStudentModel = individualStudentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualStudentModel getIndividualStudentModel() {
        return individualStudentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
