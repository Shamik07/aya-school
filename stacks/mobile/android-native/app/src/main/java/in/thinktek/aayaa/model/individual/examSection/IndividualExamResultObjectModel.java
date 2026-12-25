package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExamResultObjectModel {
    @SerializedName("individual_exam_result")
    private final IndividualExamResultModel individualExamResultModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExamResultObjectModel(IndividualExamResultModel individualExamResultModel, String errorMessage, boolean error) {
        this.individualExamResultModel = individualExamResultModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExamResultModel getIndividualExamResultModel() {
        return individualExamResultModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
