package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualQuestionBankQuestionObjectModel {
    @SerializedName("individual_question")
    private final IndividualQuestionBankQuestionModel individualQuestionBankQuestionModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualQuestionBankQuestionObjectModel(IndividualQuestionBankQuestionModel individualQuestionBankQuestionModel, String errorMessage, boolean error) {
        this.individualQuestionBankQuestionModel = individualQuestionBankQuestionModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualQuestionBankQuestionModel getIndividualQuestionBankQuestionModel() {
        return individualQuestionBankQuestionModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
