package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExStudentApplicationRequirementsObjectModel {
    @SerializedName("response")
    private final  ExStudentApplicationRequirementsModel exStudentApplicationRequirementsModel;
    @SerializedName("error_message")
    private final  String errorMessage;
    @SerializedName("error")
    private final  boolean error;

    public ExStudentApplicationRequirementsObjectModel(ExStudentApplicationRequirementsModel exStudentApplicationRequirementsModel,
                                                       String errorMessage, boolean error) {
        this.exStudentApplicationRequirementsModel = exStudentApplicationRequirementsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ExStudentApplicationRequirementsModel getExStudentApplicationRequirementsModel() {
        return exStudentApplicationRequirementsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
