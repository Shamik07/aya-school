package in.thinktek.aayaa.model.lists.social;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class NewsPagesListModel {
    @SerializedName("1")
    private final int newsPageId;
    @SerializedName("2")
    private final int hasImage;
    @SerializedName("3")
    private final String imageLink;
    @SerializedName("4")
    private final int hasText;
    @SerializedName("5")
    private final String text;
    @SerializedName("6")
    private final int isDeleted;
    @SerializedName("7")
    private final int isSubmitted;
    @SerializedName("8")
    private final int isPublished;
    @SerializedName("9")
    private final int isFlagged;
    @SerializedName("a")
    private final String isFlaggedReason;
    @SerializedName("b")
    private final int canReviewNews;

    public NewsPagesListModel(int newsPageId, int hasImage, String imageLink,
                              int hasText, String text, int isDeleted,
                              int isSubmitted, int isPublished, int isFlagged,
                              String isFlaggedReason, int canReviewNews) {
        this.newsPageId = newsPageId;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.hasText = hasText;
        this.text = text;
        this.isDeleted = isDeleted;
        this.isSubmitted = isSubmitted;
        this.isPublished = isPublished;
        this.isFlagged = isFlagged;
        this.isFlaggedReason = isFlaggedReason;
        this.canReviewNews = canReviewNews;
    }

    public int getNewsPageId() {
        return newsPageId;
    }

    public int getHasImage() {
        return hasImage;
    }

    public String getImageLink() {
        return imageLink;
    }

    public int getHasText() {
        return hasText;
    }

    public String getText() {
        return text;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getIsSubmitted() {
        return isSubmitted;
    }

    public int getIsPublished() {
        return isPublished;
    }

    public int getIsFlagged() {
        return isFlagged;
    }

    public String getIsFlaggedReason() {
        return isFlaggedReason;
    }

    public int getCanReviewNews() {
        return canReviewNews;
    }
}
