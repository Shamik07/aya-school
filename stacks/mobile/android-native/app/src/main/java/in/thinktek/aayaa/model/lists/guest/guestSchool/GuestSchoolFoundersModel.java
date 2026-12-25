package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolFoundersModel {
    @SerializedName("1")
    private final int guestFounderId;
    @SerializedName("2")
    public String name;
    @SerializedName("3")
    public String title;
    @SerializedName("4")
    public String description;
    @SerializedName("5")
    public String founderMessage;
    @SerializedName("6")
    public String image;

    public GuestSchoolFoundersModel(int guestFounderId, String name, String title,
                                    String description, String founderMessage,
                                    String image) {
        this.guestFounderId = guestFounderId;
        this.name = name;
        this.title = title;
        this.description = description;
        this.founderMessage = founderMessage;
        this.image = image;
    }

    public int getGuestFounderId() {
        return guestFounderId;
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getFounderMessage() {
        return founderMessage;
    }

    public String getImage() {
        return image;
    }
}
