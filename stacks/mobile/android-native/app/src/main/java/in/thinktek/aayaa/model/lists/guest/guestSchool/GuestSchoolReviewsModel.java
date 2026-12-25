package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolReviewsModel {
    @SerializedName("1")
    private final int guestReviewId;
    @SerializedName("2")
    public String title;
    @SerializedName("3")
    public String description;
    @SerializedName("4")
    public int stars;
    @SerializedName("5")
    public String reviewUserName;
    @SerializedName("6")
    public int reviewUserHasImage;
    @SerializedName("7")
    public String reviewUserImageLink;
    @SerializedName("8")
    public String reviewUserAbb;
    @SerializedName("9")
    public String reviewUserSubAccountType;

    @SerializedName("a")
    public int isCreator;
    @SerializedName("b")
    public int canGoToContacts;
    @SerializedName("c")
    public String dateCreated;
    @SerializedName("d")
    public int reviewUserPrimeId;
    @SerializedName("e")
    public int reviewUserAccountId;


    public GuestSchoolReviewsModel(int guestReviewId, String title, String description,
                                   int stars, String reviewUserName, int reviewUserHasImage,
                                   String reviewUserImageLink, String reviewUserAbb, String reviewUserSubAccountType,
                                   int isCreator, int canGoToContacts, String dateCreated,
                                   int reviewUserPrimeId, int reviewUserAccountId) {
        this.guestReviewId = guestReviewId;
        this.title = title;
        this.description = description;
        this.stars = stars;
        this.reviewUserName = reviewUserName;
        this.reviewUserHasImage = reviewUserHasImage;
        this.reviewUserImageLink = reviewUserImageLink;
        this.reviewUserAbb = reviewUserAbb;
        this.reviewUserSubAccountType = reviewUserSubAccountType;
        this.isCreator = isCreator;
        this.canGoToContacts = canGoToContacts;
        this.dateCreated = dateCreated;
        this.reviewUserPrimeId = reviewUserPrimeId;
        this.reviewUserAccountId = reviewUserAccountId;
    }

    public int getGuestReviewId() {
        return guestReviewId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getStars() {
        return stars;
    }

    public String getReviewUserName() {
        return reviewUserName;
    }

    public int getReviewUserHasImage() {
        return reviewUserHasImage;
    }

    public String getReviewUserImageLink() {
        return reviewUserImageLink;
    }

    public String getReviewUserAbb() {
        return reviewUserAbb;
    }

    public String getReviewUserSubAccountType() {
        return reviewUserSubAccountType;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getCanGoToContacts() {
        return canGoToContacts;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getReviewUserPrimeId() {
        return reviewUserPrimeId;
    }

    public int getReviewUserAccountId() {
        return reviewUserAccountId;
    }
}
