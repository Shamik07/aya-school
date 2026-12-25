package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestTeacherReviewModel {
    @SerializedName("1")
    private final int guestTeacherReviewId;
    @SerializedName("2")
    private final String guestTeacherReviewTitle;
    @SerializedName("3")
    private final String guestTeacherReviewDescription;
    @SerializedName("4")
    private final String subjectTitle;
    @SerializedName("5")
    private final String subjectAbb;
    @SerializedName("6")
    private final int subjectHasImage;
    @SerializedName("7")
    private final String subjectImageLink;
    @SerializedName("8")
    private final int rating;
    @SerializedName("9")
    private final int isDeleted;
    @SerializedName("a")
    private final String createdByUserName;
    @SerializedName("b")
    private final int createdByUserHasImage;
    @SerializedName("c")
    private final String createdByUserImageLink;
    @SerializedName("d")
    private final String createdByUserAbb;
    @SerializedName("e")
    private final String createdByUserSubAccountType;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final String dateModified;

    public IndividualGuestTeacherReviewModel(int guestTeacherReviewId, String guestTeacherReviewTitle,
                                             String guestTeacherReviewDescription, String subjectTitle,
                                             String subjectAbb, int subjectHasImage, String subjectImageLink,
                                             int rating, int isDeleted, String createdByUserName,
                                             int createdByUserHasImage, String createdByUserImageLink,
                                             String createdByUserAbb, String createdByUserSubAccountType,
                                             String dateCreated, String dateModified) {
        this.guestTeacherReviewId = guestTeacherReviewId;
        this.guestTeacherReviewTitle = guestTeacherReviewTitle;
        this.guestTeacherReviewDescription = guestTeacherReviewDescription;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.rating = rating;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public int getGuestTeacherReviewId() {
        return guestTeacherReviewId;
    }

    public String getGuestTeacherReviewTitle() {
        return guestTeacherReviewTitle;
    }

    public String getGuestTeacherReviewDescription() {
        return guestTeacherReviewDescription;
    }

    public String getSubjectTitle() {
        return subjectTitle;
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

    public int getRating() {
        return rating;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }
}
