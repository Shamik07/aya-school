package in.thinktek.aayaa.model.lists.library.review;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ReviewListModel {
    @SerializedName("1")
    private final int reviewId;
    @SerializedName("2")
    private final int questionHasText;
    @SerializedName("3")
    private final String questionText;
    @SerializedName("4")
    private final int questionHasImage;
    @SerializedName("5")
    private final String questionImageLink;
    @SerializedName("6")
    private final int answerHasText;
    @SerializedName("7")
    private final String answerText;
    @SerializedName("8")
    private final int answerHasImage;
    @SerializedName("9")
    private final String answerImageLink;
    @SerializedName("a")
    private int isFav;

    public ReviewListModel(int reviewId, int questionHasImage, String questionImageLink,
                           int questionHasText, String questionText, int answerHasImage,
                           String answerImageLink, int answerHasText,
                           String answerText, int isFav) {
        this.reviewId = reviewId;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.answerHasImage = answerHasImage;
        this.answerImageLink = answerImageLink;
        this.answerHasText = answerHasText;
        this.answerText = answerText;
        this.isFav = isFav;
    }

    public int getReviewId() {
        return reviewId;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getAnswerHasImage() {
        return answerHasImage;
    }

    public String getAnswerImageLink() {
        return answerImageLink;
    }

    public int getAnswerHasText() {
        return answerHasText;
    }

    public String getAnswerText() {
        return answerText;
    }

    public int getIsFav() {
        return isFav;
    }

    public void setIsFav(int isFav) {
        this.isFav = isFav;
    }
}
