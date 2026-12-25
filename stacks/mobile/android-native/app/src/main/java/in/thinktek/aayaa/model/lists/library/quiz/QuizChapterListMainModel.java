package in.thinktek.aayaa.model.lists.library.quiz;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.lists.ChaptersModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizChapterListMainModel {
    @SerializedName("1")
    private final List<ChaptersModel> listOfChaptersModel;
    @SerializedName("2")
    private final QuizChapterListLeaderBoardModel quizMainLeaderBoardModel;

    public QuizChapterListMainModel(List<ChaptersModel> listOfChaptersModel,
                                    QuizChapterListLeaderBoardModel quizMainLeaderBoardModel) {
        this.listOfChaptersModel = listOfChaptersModel;
        this.quizMainLeaderBoardModel = quizMainLeaderBoardModel;
    }

    public List<ChaptersModel> getListOfChaptersModel() {
        return listOfChaptersModel;
    }

    public QuizChapterListLeaderBoardModel getQuizMainLeaderBoardModel() {
        return quizMainLeaderBoardModel;
    }
}
