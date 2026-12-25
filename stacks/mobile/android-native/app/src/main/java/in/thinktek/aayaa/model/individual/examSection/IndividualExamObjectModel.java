package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExamObjectModel {
    @SerializedName("individual_exam")
    private final IndividualExamModel individualExamModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExamObjectModel(IndividualExamModel individualExamModel, String errorMessage, boolean error) {
        this.individualExamModel = individualExamModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExamModel getIndividualExamModel() {
        return individualExamModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
