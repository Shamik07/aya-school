package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainModel {
    @SerializedName("1")
    private final List<QuizMainSubjectListModel> quizMainSubjectListModel;
    @SerializedName("2")
    private final QuizMainLeaderBoardModel quizMainLeaderBoardModel;

    public QuizMainModel(List<QuizMainSubjectListModel> quizMainSubjectListModel, QuizMainLeaderBoardModel quizMainLeaderBoardModel) {
        this.quizMainSubjectListModel = quizMainSubjectListModel;
        this.quizMainLeaderBoardModel = quizMainLeaderBoardModel;
    }

    public List<QuizMainSubjectListModel> getQuizMainSubjectListModel() {
        return quizMainSubjectListModel;
    }

    public QuizMainLeaderBoardModel getQuizMainLeaderBoardModel() {
        return quizMainLeaderBoardModel;
    }
}
