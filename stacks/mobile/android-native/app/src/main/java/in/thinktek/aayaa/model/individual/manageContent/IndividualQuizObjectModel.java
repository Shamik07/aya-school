package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualQuizObjectModel {
    @SerializedName("individual_quiz")
    private final IndividualQuizModel individualQuizModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualQuizObjectModel(IndividualQuizModel individualQuizModel, String errorMessage, boolean error) {
        this.individualQuizModel = individualQuizModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualQuizModel getIndividualQuizModel() {
        return individualQuizModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
