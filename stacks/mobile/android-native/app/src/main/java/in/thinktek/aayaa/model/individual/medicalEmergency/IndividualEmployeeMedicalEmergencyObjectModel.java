package in.thinktek.aayaa.model.individual.medicalEmergency;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualEmployeeMedicalEmergencyObjectModel {
    @SerializedName("details_medical_emergency")
    private final IndividualEmployeeMedicalEmergencyModel individualEmployeeMedicalEmergencyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualEmployeeMedicalEmergencyObjectModel(IndividualEmployeeMedicalEmergencyModel individualEmployeeMedicalEmergencyModel, String errorMessage, boolean error) {
        this.individualEmployeeMedicalEmergencyModel = individualEmployeeMedicalEmergencyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualEmployeeMedicalEmergencyModel getIndividualEmployeeMedicalEmergencyModel() {
        return individualEmployeeMedicalEmergencyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
