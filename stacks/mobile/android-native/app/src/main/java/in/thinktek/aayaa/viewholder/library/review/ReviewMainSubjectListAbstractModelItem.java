package in.thinktek.aayaa.viewholder.library.review;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ReviewMainSubjectListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int reviewMainSubjectListRootLayout;
    private String reviewMainSubjectListHeaderType;
    private int reviewMainSubjectId;
    private String reviewMainSubjectTitle;
    private int reviewMainSubjectHasImage;
    private String reviewMainSubjectImageLink;
    private String reviewMainSubjectAbb;
    private String reviewMainNumberOfChapters;

    ReviewMainSubjectListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ReviewMainSubjectListAbstractModelItem) {
            ReviewMainSubjectListAbstractModelItem inItem = (ReviewMainSubjectListAbstractModelItem) inObject;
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

    public int getReviewMainSubjectListRootLayout() {
        return reviewMainSubjectListRootLayout;
    }

    public void setReviewMainSubjectListRootLayout(int reviewMainSubjectListRootLayout) {
        this.reviewMainSubjectListRootLayout = reviewMainSubjectListRootLayout;
    }

    public String getReviewMainSubjectListHeaderType() {
        return reviewMainSubjectListHeaderType;
    }

    public void setReviewMainSubjectListHeaderType(String reviewMainSubjectListHeaderType) {
        this.reviewMainSubjectListHeaderType = reviewMainSubjectListHeaderType;
    }

    public int getReviewMainSubjectId() {
        return reviewMainSubjectId;
    }

    public void setReviewMainSubjectId(int reviewMainSubjectId) {
        this.reviewMainSubjectId = reviewMainSubjectId;
    }

    public String getReviewMainSubjectTitle() {
        return reviewMainSubjectTitle;
    }

    public void setReviewMainSubjectTitle(String reviewMainSubjectTitle) {
        this.reviewMainSubjectTitle = reviewMainSubjectTitle;
    }

    public int getReviewMainSubjectHasImage() {
        return reviewMainSubjectHasImage;
    }

    public void setReviewMainSubjectHasImage(int reviewMainSubjectHasImage) {
        this.reviewMainSubjectHasImage = reviewMainSubjectHasImage;
    }

    public String getReviewMainSubjectImageLink() {
        return reviewMainSubjectImageLink;
    }

    public void setReviewMainSubjectImageLink(String reviewMainSubjectImageLink) {
        this.reviewMainSubjectImageLink = reviewMainSubjectImageLink;
    }

    public String getReviewMainSubjectAbb() {
        return reviewMainSubjectAbb;
    }

    public void setReviewMainSubjectAbb(String reviewMainSubjectAbb) {
        this.reviewMainSubjectAbb = reviewMainSubjectAbb;
    }

    public String getReviewMainNumberOfChapters() {
        return reviewMainNumberOfChapters;
    }

    public void setReviewMainNumberOfChapters(String reviewMainNumberOfChapters) {
        this.reviewMainNumberOfChapters = reviewMainNumberOfChapters;
    }
}