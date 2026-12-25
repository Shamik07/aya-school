package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolGalleryModel {
    @SerializedName("1")
    private final int guestSchoolImageId;
    @SerializedName("2")
    public String title;
    @SerializedName("3")
    public String description;
    @SerializedName("4")
    public String image;

    public GuestSchoolGalleryModel(int guestSchoolImageId, String title, String description, String image) {
        this.guestSchoolImageId = guestSchoolImageId;
        this.title = title;
        this.description = description;
        this.image = image;
    }

    public int getGuestSchoolImageId() {
        return guestSchoolImageId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }
}
