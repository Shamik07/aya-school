package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainObjectModel {
    @SerializedName("quiz_category")
    private final QuizMainModel quizMainModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuizMainObjectModel(QuizMainModel quizMainModel, String errorMessage, boolean error) {
        this.quizMainModel = quizMainModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public QuizMainModel getQuizMainModel() {
        return quizMainModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
