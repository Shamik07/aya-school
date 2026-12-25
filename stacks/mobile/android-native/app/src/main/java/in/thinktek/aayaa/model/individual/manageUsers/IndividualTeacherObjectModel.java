package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualTeacherObjectModel {
    @SerializedName("individual_teacher")
    private final IndividualTeacherModel individualTeacherModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualTeacherObjectModel(IndividualTeacherModel individualTeacherModel, String errorMessage, boolean error) {
        this.individualTeacherModel = individualTeacherModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualTeacherModel getIndividualTeacherModel() {
        return individualTeacherModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
