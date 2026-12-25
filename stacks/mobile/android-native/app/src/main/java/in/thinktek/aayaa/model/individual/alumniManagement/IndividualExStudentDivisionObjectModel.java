package in.thinktek.aayaa.model.individual.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExStudentDivisionObjectModel {
    @SerializedName("individual_ex_student_division")
    private final IndividualExStudentDivisionModel individualExStudentDivisionModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExStudentDivisionObjectModel(IndividualExStudentDivisionModel individualExStudentDivisionModel, String errorMessage, boolean error) {
        this.individualExStudentDivisionModel = individualExStudentDivisionModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExStudentDivisionModel getIndividualExStudentDivisionModel() {
        return individualExStudentDivisionModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
