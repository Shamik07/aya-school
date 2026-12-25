package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolHomeModel {
    @SerializedName("1")
    private final int guestHomeId;
    @SerializedName("2")
    public String title;
    @SerializedName("3")
    public String description;
    @SerializedName("4")
    public String image;

    public GuestSchoolHomeModel(int guestHomeId, String title, String description, String image) {
        this.guestHomeId = guestHomeId;
        this.title = title;
        this.description = description;
        this.image = image;
    }

    public int getGuestHomeId() {
        return guestHomeId;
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
