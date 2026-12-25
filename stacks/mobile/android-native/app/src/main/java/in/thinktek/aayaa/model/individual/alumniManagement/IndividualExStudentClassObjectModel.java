package in.thinktek.aayaa.model.individual.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExStudentClassObjectModel {
    @SerializedName("individual_ex_student_class")
    private final IndividualExStudentClassModel individualExStudentClassModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExStudentClassObjectModel(IndividualExStudentClassModel individualExStudentClassModel, String errorMessage, boolean error) {
        this.individualExStudentClassModel = individualExStudentClassModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExStudentClassModel getIndividualExStudentClassModel() {
        return individualExStudentClassModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
