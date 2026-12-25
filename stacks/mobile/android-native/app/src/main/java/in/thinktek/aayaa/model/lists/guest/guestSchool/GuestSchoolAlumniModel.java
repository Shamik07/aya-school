package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolAlumniModel {
    @SerializedName("1")
    private final int guestAlumniId;
    @SerializedName("2")
    public String name;
    @SerializedName("3")
    public String occupation;
    @SerializedName("4")
    public String image;
    @SerializedName("5")
    private final String batch;
    @SerializedName("6")
    public String description;
    @SerializedName("7")
    private final int isActiveExStudent;

    public GuestSchoolAlumniModel(int guestAlumniId, String name, String occupation,
                                  String image, String batch, String description,
                                  int isActiveExStudent) {
        this.guestAlumniId = guestAlumniId;
        this.name = name;
        this.occupation = occupation;
        this.image = image;
        this.batch = batch;
        this.description = description;
        this.isActiveExStudent = isActiveExStudent;
    }

    public int getGuestAlumniId() {
        return guestAlumniId;
    }

    public String getName() {
        return name;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getImage() {
        return image;
    }

    public String getBatch() {
        return batch;
    }

    public String getDescription() {
        return description;
    }

    public int getIsActiveExStudent() {
        return isActiveExStudent;
    }
}
