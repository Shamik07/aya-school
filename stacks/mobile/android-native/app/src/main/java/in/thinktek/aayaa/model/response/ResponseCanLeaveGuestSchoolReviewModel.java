package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseCanLeaveGuestSchoolReviewModel {
    @SerializedName("1")
    private final boolean result;
    @SerializedName("2")
    private final int guestReviewId;
    @SerializedName("3")
    private final String title;
    @SerializedName("4")
    private final String description;
    @SerializedName("5")
    private final int stars;

    public ResponseCanLeaveGuestSchoolReviewModel(boolean result, int guestReviewId, String title, String description, int stars) {
        this.result = result;
        this.guestReviewId = guestReviewId;
        this.title = title;
        this.description = description;
        this.stars = stars;
    }

    public boolean isResult() {
        return result;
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
}
