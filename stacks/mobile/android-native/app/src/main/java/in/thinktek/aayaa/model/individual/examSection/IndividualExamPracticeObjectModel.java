package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExamPracticeObjectModel {
    @SerializedName("individual_exam_practice")
    private final IndividualExamPracticeModel individualExamPracticeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExamPracticeObjectModel(IndividualExamPracticeModel individualExamPracticeModel, String errorMessage, boolean error) {
        this.individualExamPracticeModel = individualExamPracticeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExamPracticeModel getIndividualExamPracticeModel() {
        return individualExamPracticeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
