package in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizDataSetObjectModel {
    @SerializedName("1")
    private final List<QuizDataSetModel> listOfQuizDataSetModel;
    @SerializedName("2")
    private final int quizDifficultyGradient;

    public QuizDataSetObjectModel(List<QuizDataSetModel> listOfQuizDataSetModel, int quizDifficultyGradient) {
        this.listOfQuizDataSetModel = listOfQuizDataSetModel;
        this.quizDifficultyGradient = quizDifficultyGradient;
    }

    public List<QuizDataSetModel> getListOfQuizDataSetModel() {
        return listOfQuizDataSetModel;
    }

    public int getQuizDifficultyGradient() {
        return quizDifficultyGradient;
    }
}
