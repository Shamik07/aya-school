package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualMainExamResultMainObjectModel {
    @SerializedName("individual_main_exam_result")
    private final IndividualMainExamResultObjectModel individualMainExamResultObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualMainExamResultMainObjectModel(IndividualMainExamResultObjectModel individualMainExamResultObjectModel, String errorMessage, boolean error) {
        this.individualMainExamResultObjectModel = individualMainExamResultObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualMainExamResultObjectModel getIndividualMainExamResultObjectModel() {
        return individualMainExamResultObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
