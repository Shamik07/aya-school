package in.thinktek.aayaa.model.individual.medicalEmergency;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualStudentMedicalEmergencyObjectModel {
    @SerializedName("details_medical_emergency")
    private final IndividualStudentMedicalEmergencyModel individualStudentMedicalEmergencyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualStudentMedicalEmergencyObjectModel(IndividualStudentMedicalEmergencyModel individualStudentMedicalEmergencyModel, String errorMessage, boolean error) {
        this.individualStudentMedicalEmergencyModel = individualStudentMedicalEmergencyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualStudentMedicalEmergencyModel getIndividualStudentMedicalEmergencyModel() {
        return individualStudentMedicalEmergencyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
