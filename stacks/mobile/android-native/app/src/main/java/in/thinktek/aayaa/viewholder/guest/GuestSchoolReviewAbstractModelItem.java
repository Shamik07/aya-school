package in.thinktek.aayaa.viewholder.guest;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolReviewAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestReviewId;
    private int guestSchoolRootLayout;
    private int guestSchoolAdapterPosition;

    public String title;
    public String description;
    private int stars;
    private String reviewUserName;
    private int reviewUserHasImage;
    private String reviewUserImageLink;
    private String reviewUserAbb;
    private String reviewUserSubAccountType;
    private int isCreator;
    private int canGoToContacts;
    private String dateCreated;
    private int reviewUserPrimeId;
    private int reviewUserAccountId;
    private View coordinatorLayout;

    GuestSchoolReviewAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolReviewAbstractModelItem) {
            GuestSchoolReviewAbstractModelItem inItem = (GuestSchoolReviewAbstractModelItem) inObject;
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

    int getGuestSchoolRootLayout() {
        return guestSchoolRootLayout;
    }

    public void setGuestSchoolRootLayout(int guestSchoolRootLayout) {
        this.guestSchoolRootLayout = guestSchoolRootLayout;
    }

    public int getGuestReviewId() {
        return guestReviewId;
    }

    public void setGuestReviewId(int guestReviewId) {
        this.guestReviewId = guestReviewId;
    }

    public int getGuestSchoolAdapterPosition() {
        return guestSchoolAdapterPosition;
    }

    public void setGuestSchoolAdapterPosition(int guestSchoolAdapterPosition) {
        this.guestSchoolAdapterPosition = guestSchoolAdapterPosition;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getReviewUserName() {
        return reviewUserName;
    }

    public void setReviewUserName(String reviewUserName) {
        this.reviewUserName = reviewUserName;
    }

    public int getReviewUserHasImage() {
        return reviewUserHasImage;
    }

    public void setReviewUserHasImage(int reviewUserHasImage) {
        this.reviewUserHasImage = reviewUserHasImage;
    }

    public String getReviewUserImageLink() {
        return reviewUserImageLink;
    }

    public void setReviewUserImageLink(String reviewUserImageLink) {
        this.reviewUserImageLink = reviewUserImageLink;
    }

    public String getReviewUserAbb() {
        return reviewUserAbb;
    }

    public void setReviewUserAbb(String reviewUserAbb) {
        this.reviewUserAbb = reviewUserAbb;
    }

    public String getReviewUserSubAccountType() {
        return reviewUserSubAccountType;
    }

    public void setReviewUserSubAccountType(String reviewUserSubAccountType) {
        this.reviewUserSubAccountType = reviewUserSubAccountType;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getCanGoToContacts() {
        return canGoToContacts;
    }

    public void setCanGoToContacts(int canGoToContacts) {
        this.canGoToContacts = canGoToContacts;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getReviewUserPrimeId() {
        return reviewUserPrimeId;
    }

    public void setReviewUserPrimeId(int reviewUserPrimeId) {
        this.reviewUserPrimeId = reviewUserPrimeId;
    }

    public int getReviewUserAccountId() {
        return reviewUserAccountId;
    }

    public void setReviewUserAccountId(int reviewUserAccountId) {
        this.reviewUserAccountId = reviewUserAccountId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}