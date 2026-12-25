package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolStaffModel {
    @SerializedName("1")
    private final int staffId;
    @SerializedName("2")
    public String name;
    @SerializedName("3")
    public String title;
    @SerializedName("4")
    public String description;
    @SerializedName("5")
    private final String image;

    public GuestSchoolStaffModel(int staffId, String name, String title, String description, String image) {
        this.staffId = staffId;
        this.name = name;
        this.title = title;
        this.description = description;
        this.image = image;
    }

    public int getStaffId() {
        return staffId;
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

    public String getImage() {
        return image;
    }
}
