package in.thinktek.aayaa.model.lists.library.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizChapterListMainObjectModel {
    @SerializedName("quiz")
    private final QuizChapterListMainModel quizChapterListMainModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuizChapterListMainObjectModel(QuizChapterListMainModel quizChapterListMainModel, String errorMessage, boolean error) {
        this.quizChapterListMainModel = quizChapterListMainModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public QuizChapterListMainModel getQuizChapterListMainModel() {
        return quizChapterListMainModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
