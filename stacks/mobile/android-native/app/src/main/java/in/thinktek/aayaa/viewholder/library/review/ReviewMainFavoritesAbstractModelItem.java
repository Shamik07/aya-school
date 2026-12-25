package in.thinktek.aayaa.viewholder.library.review;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ReviewMainFavoritesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int reviewMainFavoritesRootLayout;
    private String reviewMainFavoritesHeaderType;
    private int reviewMainFavoriteId;
    private String reviewMainFavoriteTitle;
    private int reviewMainFavoriteHasImage;
    private String reviewMainFavoriteImageLink;
    private String reviewMainFavoriteAbb;
    private String reviewMainNumberOfFavorites;

    ReviewMainFavoritesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ReviewMainFavoritesAbstractModelItem) {
            ReviewMainFavoritesAbstractModelItem inItem = (ReviewMainFavoritesAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getReviewMainFavoritesRootLayout() {
        return reviewMainFavoritesRootLayout;
    }

    public void setReviewMainFavoritesRootLayout(int reviewMainFavoritesRootLayout) {
        this.reviewMainFavoritesRootLayout = reviewMainFavoritesRootLayout;
    }

    public String getReviewMainFavoritesHeaderType() {
        return reviewMainFavoritesHeaderType;
    }

    public void setReviewMainFavoritesHeaderType(String reviewMainFavoritesHeaderType) {
        this.reviewMainFavoritesHeaderType = reviewMainFavoritesHeaderType;
    }

    public int getReviewMainFavoriteId() {
        return reviewMainFavoriteId;
    }

    public void setReviewMainFavoriteId(int reviewMainFavoriteId) {
        this.reviewMainFavoriteId = reviewMainFavoriteId;
    }

    public String getReviewMainFavoriteTitle() {
        return reviewMainFavoriteTitle;
    }

    public void setReviewMainFavoriteTitle(String reviewMainFavoriteTitle) {
        this.reviewMainFavoriteTitle = reviewMainFavoriteTitle;
    }

    public int getReviewMainFavoriteHasImage() {
        return reviewMainFavoriteHasImage;
    }

    public void setReviewMainFavoriteHasImage(int reviewMainFavoriteHasImage) {
        this.reviewMainFavoriteHasImage = reviewMainFavoriteHasImage;
    }

    public String getReviewMainFavoriteImageLink() {
        return reviewMainFavoriteImageLink;
    }

    public void setReviewMainFavoriteImageLink(String reviewMainFavoriteImageLink) {
        this.reviewMainFavoriteImageLink = reviewMainFavoriteImageLink;
    }

    public String getReviewMainFavoriteAbb() {
        return reviewMainFavoriteAbb;
    }

    public void setReviewMainFavoriteAbb(String reviewMainFavoriteAbb) {
        this.reviewMainFavoriteAbb = reviewMainFavoriteAbb;
    }

    public String getReviewMainNumberOfFavorites() {
        return reviewMainNumberOfFavorites;
    }

    public void setReviewMainNumberOfFavorites(String reviewMainNumberOfFavorites) {
        this.reviewMainNumberOfFavorites = reviewMainNumberOfFavorites;
    }
}