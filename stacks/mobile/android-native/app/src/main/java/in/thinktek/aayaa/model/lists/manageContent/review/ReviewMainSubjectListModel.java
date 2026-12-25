package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewMainSubjectListModel {
    @SerializedName("1")
    private final int reviewMainSubjectId;
    @SerializedName("2")
    private final String reviewMainSubjectTitle;
    @SerializedName("3")
    private final int reviewMainSubjectHasImage;
    @SerializedName("4")
    private final String reviewMainSubjectImageLink;
    @SerializedName("5")
    private final String reviewMainSubjectAbb;
    @SerializedName("6")
    private final String reviewMainNumberOfChapters;

    public ReviewMainSubjectListModel(int reviewMainSubjectId, String reviewMainSubjectTitle, int reviewMainSubjectHasImage,
                                      String reviewMainSubjectImageLink, String reviewMainSubjectAbb, String reviewMainNumberOfChapters) {
        this.reviewMainSubjectId = reviewMainSubjectId;
        this.reviewMainSubjectTitle = reviewMainSubjectTitle;
        this.reviewMainSubjectHasImage = reviewMainSubjectHasImage;
        this.reviewMainSubjectImageLink = reviewMainSubjectImageLink;
        this.reviewMainSubjectAbb = reviewMainSubjectAbb;
        this.reviewMainNumberOfChapters = reviewMainNumberOfChapters;
    }

    public int getReviewMainSubjectId() {
        return reviewMainSubjectId;
    }

    public String getReviewMainSubjectTitle() {
        return reviewMainSubjectTitle;
    }

    public int getReviewMainSubjectHasImage() {
        return reviewMainSubjectHasImage;
    }

    public String getReviewMainSubjectImageLink() {
        return reviewMainSubjectImageLink;
    }

    public String getReviewMainSubjectAbb() {
        return reviewMainSubjectAbb;
    }

    public String getReviewMainNumberOfChapters() {
        return reviewMainNumberOfChapters;
    }
}
