package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExStudentObjectModel {
    @SerializedName("individual_ex_student")
    private final IndividualExStudentModel individualExStudentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExStudentObjectModel(IndividualExStudentModel individualExStudentModel, String errorMessage, boolean error) {
        this.individualExStudentModel = individualExStudentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExStudentModel getIndividualExStudentModel() {
        return individualExStudentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
