package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewMainFavoritesModel {
    @SerializedName("1")
    private final int reviewMainFavoritesHasImage;
    @SerializedName("2")
    private final String reviewMainFavoritesImageLink;
    @SerializedName("3")
    private final String reviewMainFavoritesAbb;
    @SerializedName("4")
    private final String reviewMainNumberOfFavorites;

    public ReviewMainFavoritesModel(int reviewMainFavoritesHasImage, String reviewMainFavoritesImageLink,
                                    String reviewMainFavoritesAbb, String reviewMainNumberOfFavorites) {
        this.reviewMainFavoritesHasImage = reviewMainFavoritesHasImage;
        this.reviewMainFavoritesImageLink = reviewMainFavoritesImageLink;
        this.reviewMainFavoritesAbb = reviewMainFavoritesAbb;
        this.reviewMainNumberOfFavorites = reviewMainNumberOfFavorites;
    }

    public int getReviewMainFavoritesHasImage() {
        return reviewMainFavoritesHasImage;
    }

    public String getReviewMainFavoritesImageLink() {
        return reviewMainFavoritesImageLink;
    }

    public String getReviewMainFavoritesAbb() {
        return reviewMainFavoritesAbb;
    }

    public String getReviewMainNumberOfFavorites() {
        return reviewMainNumberOfFavorites;
    }
}
