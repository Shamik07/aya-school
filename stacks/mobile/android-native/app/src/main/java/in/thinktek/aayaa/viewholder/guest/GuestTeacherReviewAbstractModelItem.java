package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestTeacherReviewAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private int guestTeacherReviewId;
    private String reviewTitle;
    private int review;
    private String reviewDescription;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    String userSubAccountType;
    private String reviewTimeStamp;
    private String subjectTitle;

    private int reviewIsPending;
    private int guestTeacherReviewRootLayout;
    private int guestTeacherReviewAdapterPosition;


    GuestTeacherReviewAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestTeacherReviewAbstractModelItem) {
            GuestTeacherReviewAbstractModelItem inItem = (GuestTeacherReviewAbstractModelItem) inObject;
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

    public int getGuestTeacherReviewId() {
        return guestTeacherReviewId;
    }

    public void setGuestTeacherReviewId(int guestTeacherReviewId) {
        this.guestTeacherReviewId = guestTeacherReviewId;
    }

    int getGuestTeacherReviewRootLayout() {
        return guestTeacherReviewRootLayout;
    }

    public void setGuestTeacherReviewRootLayout(int guestTeacherReviewRootLayout) {
        this.guestTeacherReviewRootLayout = guestTeacherReviewRootLayout;
    }

    public int getGuestTeacherReviewAdapterPosition() {
        return guestTeacherReviewAdapterPosition;
    }

    public void setGuestTeacherReviewAdapterPosition(int guestTeacherReviewAdapterPosition) {
        this.guestTeacherReviewAdapterPosition = guestTeacherReviewAdapterPosition;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getReview() {
        return review;
    }

    public void setReview(int review) {
        this.review = review;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public void setReviewTitle(String reviewTitle) {
        this.reviewTitle = reviewTitle;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }

    public void setReviewDescription(String reviewDescription) {
        this.reviewDescription = reviewDescription;
    }

    public String getReviewTimeStamp() {
        return reviewTimeStamp;
    }

    public void setReviewTimeStamp(String reviewTimeStamp) {
        this.reviewTimeStamp = reviewTimeStamp;
    }

    public int getReviewIsPending() {
        return reviewIsPending;
    }

    public void setReviewIsPending(int reviewIsPending) {
        this.reviewIsPending = reviewIsPending;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }
}