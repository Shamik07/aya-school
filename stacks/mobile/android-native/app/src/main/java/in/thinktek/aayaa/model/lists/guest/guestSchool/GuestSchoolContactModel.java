package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolContactModel {
    @SerializedName("1")
    private final int guestContactId;
    @SerializedName("2")
    public String name;
    @SerializedName("3")
    public String type;
    @SerializedName("4")
    public String description;

    public GuestSchoolContactModel(int guestContactId, String name, String type, String description) {
        this.guestContactId = guestContactId;
        this.name = name;
        this.type = type;
        this.description = description;
    }

    public int getGuestContactId() {
        return guestContactId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}
