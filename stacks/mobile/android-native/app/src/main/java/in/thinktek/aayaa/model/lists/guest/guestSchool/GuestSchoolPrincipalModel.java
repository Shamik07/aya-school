package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolPrincipalModel {
    @SerializedName("1")
    private final int principalId;
    @SerializedName("2")
    public String name;
    @SerializedName("3")
    public String title;
    @SerializedName("4")
    public String description;
    @SerializedName("5")
    private final String principalMessage;
    @SerializedName("6")
    public String image;

    public GuestSchoolPrincipalModel(int principalId, String name, String title,
                                     String description, String principalMessage,
                                     String image) {
        this.principalId = principalId;
        this.name = name;
        this.title = title;
        this.description = description;
        this.principalMessage = principalMessage;
        this.image = image;
    }

    public int getPrincipalId() {
        return principalId;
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

    public String getPrincipalMessage() {
        return principalMessage;
    }

    public String getImage() {
        return image;
    }
}
