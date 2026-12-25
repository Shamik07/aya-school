package in.thinktek.aayaa.model.lists.home.eAndR.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRStudentMainObjectModel {
    @SerializedName("e_and_r")
    private final EandRStudentObjectModel eandRStudentObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EandRStudentMainObjectModel(EandRStudentObjectModel eandRStudentObjectModel, String errorMessage, boolean error) {
        this.eandRStudentObjectModel = eandRStudentObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public EandRStudentObjectModel getEandRStudentObjectModel() {
        return eandRStudentObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
