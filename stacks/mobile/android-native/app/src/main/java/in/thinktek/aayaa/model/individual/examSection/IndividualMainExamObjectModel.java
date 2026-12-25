package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualMainExamObjectModel {
    @SerializedName("individual_main_exam")
    private final IndividualMainExamModel individualMainExamModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualMainExamObjectModel(IndividualMainExamModel individualMainExamModel, String errorMessage, boolean error) {
        this.individualMainExamModel = individualMainExamModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualMainExamModel getIndividualMainExamModel() {
        return individualMainExamModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
