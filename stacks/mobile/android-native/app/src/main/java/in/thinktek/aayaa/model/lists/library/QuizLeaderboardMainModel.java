package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizLeaderboardMainModel {
    @SerializedName("1")
    private final QuizLeaderboardYouModel quizLeaderboardYouSchoolModel;
    @SerializedName("2")
    private final QuizLeaderboardYouModel quizLeaderboardYouAppModel;
    @SerializedName("3")
    private final List<QuizLeaderboardStudentModel> listOfQuizLeaderboardStudentSchoolModel;
    @SerializedName("4")
    private final List<QuizLeaderboardStudentModel> listOfQuizLeaderboardStudentAppModel;

    public QuizLeaderboardMainModel(QuizLeaderboardYouModel quizLeaderboardYouSchoolModel,
                                    QuizLeaderboardYouModel quizLeaderboardYouAppModel,
                                    List<QuizLeaderboardStudentModel> listOfQuizLeaderboardStudentSchoolModel,
                                    List<QuizLeaderboardStudentModel> listOfQuizLeaderboardStudentAppModel) {
        this.quizLeaderboardYouSchoolModel = quizLeaderboardYouSchoolModel;
        this.quizLeaderboardYouAppModel = quizLeaderboardYouAppModel;
        this.listOfQuizLeaderboardStudentSchoolModel = listOfQuizLeaderboardStudentSchoolModel;
        this.listOfQuizLeaderboardStudentAppModel = listOfQuizLeaderboardStudentAppModel;
    }

    public QuizLeaderboardYouModel getQuizLeaderboardYouSchoolModel() {
        return quizLeaderboardYouSchoolModel;
    }

    public QuizLeaderboardYouModel getQuizLeaderboardYouAppModel() {
        return quizLeaderboardYouAppModel;
    }

    public List<QuizLeaderboardStudentModel> getListOfQuizLeaderboardStudentSchoolModel() {
        return listOfQuizLeaderboardStudentSchoolModel;
    }

    public List<QuizLeaderboardStudentModel> getListOfQuizLeaderboardStudentAppModel() {
        return listOfQuizLeaderboardStudentAppModel;
    }
}
