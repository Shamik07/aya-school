package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualClassroomObjectModel {
    @SerializedName("individual_classroom")
    private final IndividualClassroomModel individualClassroomModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualClassroomObjectModel(IndividualClassroomModel individualClassroomModel, String errorMessage, boolean error) {
        this.individualClassroomModel = individualClassroomModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualClassroomModel getIndividualClassroomModel() {
        return individualClassroomModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
