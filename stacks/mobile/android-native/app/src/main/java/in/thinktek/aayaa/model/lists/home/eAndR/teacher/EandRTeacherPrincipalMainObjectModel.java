package in.thinktek.aayaa.model.lists.home.eAndR.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRTeacherPrincipalMainObjectModel {
    @SerializedName("e_and_r")
    private final EandRTeacherPrincipalObjectModel eandRTeacherPrincipalObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EandRTeacherPrincipalMainObjectModel(EandRTeacherPrincipalObjectModel eandRTeacherPrincipalObjectModel, String errorMessage, boolean error) {
        this.eandRTeacherPrincipalObjectModel = eandRTeacherPrincipalObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public EandRTeacherPrincipalObjectModel getEandRTeacherPrincipalObjectModel() {
        return eandRTeacherPrincipalObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
