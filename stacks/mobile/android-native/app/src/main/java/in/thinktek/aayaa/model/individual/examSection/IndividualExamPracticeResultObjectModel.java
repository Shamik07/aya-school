package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExamPracticeResultObjectModel {
    @SerializedName("individual_practice_exam_result")
    private final IndividualExamPracticeResultModel individualExamPracticeResultModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExamPracticeResultObjectModel(IndividualExamPracticeResultModel individualExamPracticeResultModel, String errorMessage, boolean error) {
        this.individualExamPracticeResultModel = individualExamPracticeResultModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExamPracticeResultModel getIndividualExamPracticeResultModel() {
        return individualExamPracticeResultModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
