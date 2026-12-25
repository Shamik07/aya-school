package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainSubjectListModel {
    @SerializedName("1")
    private final int quizMainSubjectId;
    @SerializedName("2")
    private final String quizMainSubjectTitle;
    @SerializedName("3")
    private final int quizMainSubjectHasImage;
    @SerializedName("4")
    private final String quizMainSubjectImageLink;
    @SerializedName("5")
    private final String quizMainSubjectAbb;
    @SerializedName("6")
    private final String quizMainRankUserDetails;
    @SerializedName("7")
    private final String quizMainRankOneDetails;

    public QuizMainSubjectListModel(int quizMainSubjectId, String quizMainSubjectTitle,
                                    int quizMainSubjectHasImage, String quizMainSubjectImageLink,
                                    String quizMainSubjectAbb, String quizMainRankUserDetails,
                                    String quizMainRankOneDetails) {
        this.quizMainSubjectId = quizMainSubjectId;
        this.quizMainSubjectTitle = quizMainSubjectTitle;
        this.quizMainSubjectHasImage = quizMainSubjectHasImage;
        this.quizMainSubjectImageLink = quizMainSubjectImageLink;
        this.quizMainSubjectAbb = quizMainSubjectAbb;
        this.quizMainRankUserDetails = quizMainRankUserDetails;
        this.quizMainRankOneDetails = quizMainRankOneDetails;
    }

    public int getQuizMainSubjectId() {
        return quizMainSubjectId;
    }

    public String getQuizMainSubjectTitle() {
        return quizMainSubjectTitle;
    }

    public int getQuizMainSubjectHasImage() {
        return quizMainSubjectHasImage;
    }

    public String getQuizMainSubjectImageLink() {
        return quizMainSubjectImageLink;
    }

    public String getQuizMainSubjectAbb() {
        return quizMainSubjectAbb;
    }

    public String getQuizMainRankUserDetails() {
        return quizMainRankUserDetails;
    }

    public String getQuizMainRankOneDetails() {
        return quizMainRankOneDetails;
    }
}
