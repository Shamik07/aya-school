package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolLocationModel {
    @SerializedName("1")
    private final  double guestSchoolLat;
    @SerializedName("2")
    private final  double guestSchoolLon;
    @SerializedName("3")
    private final  String schoolTitle;
    @SerializedName("4")
    private final  String schoolAddress;

    public GuestSchoolLocationModel(double guestSchoolLat, double guestSchoolLon, String schoolTitle, String schoolAddress) {
        this.guestSchoolLat = guestSchoolLat;
        this.guestSchoolLon = guestSchoolLon;
        this.schoolTitle = schoolTitle;
        this.schoolAddress = schoolAddress;
    }

    public double getGuestSchoolLat() {
        return guestSchoolLat;
    }

    public double getGuestSchoolLon() {
        return guestSchoolLon;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAddress() {
        return schoolAddress;
    }
}
