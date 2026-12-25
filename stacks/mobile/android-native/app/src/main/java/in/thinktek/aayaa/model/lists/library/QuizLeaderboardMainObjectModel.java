package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizLeaderboardMainObjectModel {
    @SerializedName("leaderboard")
    private final QuizLeaderboardMainModel quizChapterListMainModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuizLeaderboardMainObjectModel(QuizLeaderboardMainModel quizChapterListMainModel, String errorMessage, boolean error) {
        this.quizChapterListMainModel = quizChapterListMainModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public QuizLeaderboardMainModel getQuizLeaderboardMainModel() {
        return quizChapterListMainModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
