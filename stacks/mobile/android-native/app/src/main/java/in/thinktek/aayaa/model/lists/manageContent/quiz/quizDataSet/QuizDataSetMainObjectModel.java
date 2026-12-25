package in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizDataSetMainObjectModel {
    @SerializedName("quiz")
    private final QuizDataSetObjectModel quizDataSetObjectModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuizDataSetMainObjectModel(QuizDataSetObjectModel quizDataSetObjectModels, String errorMessage, boolean error) {
        this.quizDataSetObjectModels = quizDataSetObjectModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public QuizDataSetObjectModel getQuizDataSetObjectModels() {
        return quizDataSetObjectModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
