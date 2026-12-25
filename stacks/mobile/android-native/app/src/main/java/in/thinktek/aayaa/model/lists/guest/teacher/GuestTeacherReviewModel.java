package in.thinktek.aayaa.model.lists.guest.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherReviewModel {
    @SerializedName("1")
    private final int guestTeacherReviewId;
    @SerializedName("2")
    private final String reviewTitle;
    @SerializedName("3")
    private final int review;
    @SerializedName("4")
    private final String reviewDescription;
    @SerializedName("5")
    private final String userName;
    @SerializedName("6")
    private final int userHasImage;
    @SerializedName("7")
    private final String userImageLink;
    @SerializedName("8")
    private final String userAbb;
    @SerializedName("9")
    private final String userSubAccountType;
    @SerializedName("a")
    private final String reviewDate;
    @SerializedName("b")
    private final String subjectTitle;

    public GuestTeacherReviewModel(int guestTeacherReviewId, String reviewTitle, int review,
                                   String reviewDescription, String userName, int userHasImage,
                                   String userImageLink, String userAbb, String userSubAccountType,
                                   String reviewDate, String subjectTitle) {
        this.guestTeacherReviewId = guestTeacherReviewId;
        this.reviewTitle = reviewTitle;
        this.review = review;
        this.reviewDescription = reviewDescription;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.userSubAccountType = userSubAccountType;
        this.reviewDate = reviewDate;
        this.subjectTitle = subjectTitle;
    }

    public int getGuestTeacherReviewId() {
        return guestTeacherReviewId;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public int getReview() {
        return review;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }
}
