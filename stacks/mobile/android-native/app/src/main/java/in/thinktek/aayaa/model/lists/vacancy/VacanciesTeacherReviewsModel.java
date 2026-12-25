package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class VacanciesTeacherReviewsModel {
    @SerializedName("1")
    private final int guestTeacherReviewId;
    @SerializedName("2")
    private final String reviewTitle;
    @SerializedName("3")
    private final String reviewDescription;
    @SerializedName("4")
    private final int review;
    @SerializedName("5")
    private final String teacherName;
    @SerializedName("6")
    private final String teacherImageLink;
    @SerializedName("7")
    private final String hiredForThePostOf;

    @SerializedName("8")
    private final int reviewLeft;
    @SerializedName("9")
    private final String dateApproved;

    public VacanciesTeacherReviewsModel(int guestTeacherReviewId, String reviewTitle, String reviewDescription,
                                        int review, String teacherName, String teacherImageLink,
                                        String hiredForThePostOf, int reviewLeft,
                                        String dateApproved) {
        this.guestTeacherReviewId = guestTeacherReviewId;
        this.reviewTitle = reviewTitle;
        this.reviewDescription = reviewDescription;
        this.review = review;
        this.teacherName = teacherName;
        this.teacherImageLink = teacherImageLink;
        this.hiredForThePostOf = hiredForThePostOf;
        this.reviewLeft = reviewLeft;
        this.dateApproved = dateApproved;
    }

    public int getGuestTeacherReviewId() {
        return guestTeacherReviewId;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }

    public int getReview() {
        return review;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getHiredForThePostOf() {
        return hiredForThePostOf;
    }

    public int getReviewLeft() {
        return reviewLeft;
    }

    public String getDateApproved() {
        return dateApproved;
    }
}
