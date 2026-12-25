package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentReviewModel {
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
    private final String subjectName;
    @SerializedName("7")
    private final String subjectAbb;
    @SerializedName("8")
    private final int subjectHasImage;
    @SerializedName("9")
    private final String subjectImageLink;

    @SerializedName("a")
    private final String chapterName;
    @SerializedName("b")
    private final String favCount;
    @SerializedName("c")
    private final String dateCreated;

    public ManageContentReviewModel(int reviewId, int questionHasText, String questionText,
                                    int questionHasImage, String questionImageLink,
                                    String subjectName, String subjectAbb, int subjectHasImage,
                                    String subjectImageLink, String chapterName,
                                    String favCount, String dateCreated) {
        this.reviewId = reviewId;
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.subjectName = subjectName;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.chapterName = chapterName;
        this.favCount = favCount;
        this.dateCreated = dateCreated;
    }

    public int getReviewId() {
        return reviewId;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getFavCount() {
        return favCount;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}

