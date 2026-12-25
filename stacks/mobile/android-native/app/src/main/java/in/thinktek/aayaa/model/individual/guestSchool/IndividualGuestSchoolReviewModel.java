package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestSchoolReviewModel {
    @SerializedName("1")
    private final int guestGuestSchoolReviewId;
    @SerializedName("2")
    private final String guestGuestSchoolReviewTitle;
    @SerializedName("3")
    private final String guestGuestSchoolReviewDescription;
    @SerializedName("4")
    private final String guestSchoolTitle;
    @SerializedName("5")
    private final String guestSchoolAbb;
    @SerializedName("6")
    private final int guestSchoolHasImage;
    @SerializedName("7")
    private final String guestSchoolImageLink;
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

    public IndividualGuestSchoolReviewModel(int guestGuestSchoolReviewId, String guestGuestSchoolReviewTitle,
                                            String guestGuestSchoolReviewDescription, String guestSchoolTitle,
                                            String guestSchoolAbb, int guestSchoolHasImage, String guestSchoolImageLink,
                                            int rating, int isDeleted, String createdByUserName,
                                            int createdByUserHasImage, String createdByUserImageLink,
                                            String createdByUserAbb, String createdByUserSubAccountType,
                                            String dateCreated, String dateModified) {
        this.guestGuestSchoolReviewId = guestGuestSchoolReviewId;
        this.guestGuestSchoolReviewTitle = guestGuestSchoolReviewTitle;
        this.guestGuestSchoolReviewDescription = guestGuestSchoolReviewDescription;
        this.guestSchoolTitle = guestSchoolTitle;
        this.guestSchoolAbb = guestSchoolAbb;
        this.guestSchoolHasImage = guestSchoolHasImage;
        this.guestSchoolImageLink = guestSchoolImageLink;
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

    public int getGuestSchoolReviewId() {
        return guestGuestSchoolReviewId;
    }

    public String getGuestSchoolReviewTitle() {
        return guestGuestSchoolReviewTitle;
    }

    public String getGuestSchoolReviewDescription() {
        return guestGuestSchoolReviewDescription;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public String getGuestSchoolAbb() {
        return guestSchoolAbb;
    }

    public int getGuestSchoolHasImage() {
        return guestSchoolHasImage;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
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
