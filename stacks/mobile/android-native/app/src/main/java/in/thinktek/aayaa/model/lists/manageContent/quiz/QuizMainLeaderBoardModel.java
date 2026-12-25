package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainLeaderBoardModel {
    @SerializedName("1")
    private final int quizMainLeaderBoardHasImage;
    @SerializedName("2")
    private final String quizMainLeaderBoardImageLink;
    @SerializedName("3")
    private final String quizMainLeaderBoardAbb;
    @SerializedName("4")
    private final String quizMainLeaderBoardClassRank;
    @SerializedName("5")
    private final String quizMainLeaderBoardAppRank;
    @SerializedName("6")
    private final String quizMainLeaderBoardPoints;
    @SerializedName("7")
    private final String quizMainRankOneDetails;

    public QuizMainLeaderBoardModel(int quizMainLeaderBoardHasImage, String quizMainLeaderBoardImageLink,
                                    String quizMainLeaderBoardAbb, String quizMainLeaderBoardClassRank,
                                    String quizMainLeaderBoardAppRank, String quizMainLeaderBoardPoints,
                                    String quizMainRankOneDetails) {
        this.quizMainLeaderBoardHasImage = quizMainLeaderBoardHasImage;
        this.quizMainLeaderBoardImageLink = quizMainLeaderBoardImageLink;
        this.quizMainLeaderBoardAbb = quizMainLeaderBoardAbb;
        this.quizMainLeaderBoardClassRank = quizMainLeaderBoardClassRank;
        this.quizMainLeaderBoardAppRank = quizMainLeaderBoardAppRank;
        this.quizMainLeaderBoardPoints = quizMainLeaderBoardPoints;
        this.quizMainRankOneDetails = quizMainRankOneDetails;
    }

    public int getQuizMainLeaderBoardHasImage() {
        return quizMainLeaderBoardHasImage;
    }

    public String getQuizMainLeaderBoardImageLink() {
        return quizMainLeaderBoardImageLink;
    }

    public String getQuizMainLeaderBoardAbb() {
        return quizMainLeaderBoardAbb;
    }

    public String getQuizMainLeaderBoardClassRank() {
        return quizMainLeaderBoardClassRank;
    }

    public String getQuizMainLeaderBoardAppRank() {
        return quizMainLeaderBoardAppRank;
    }

    public String getQuizMainLeaderBoardPoints() {
        return quizMainLeaderBoardPoints;
    }

    public String getQuizMainRankOneDetails() {
        return quizMainRankOneDetails;
    }
}
