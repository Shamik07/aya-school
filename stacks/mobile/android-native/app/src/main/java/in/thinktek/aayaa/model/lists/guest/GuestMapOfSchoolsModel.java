package in.thinktek.aayaa.model.lists.guest;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestMapOfSchoolsModel {
    @SerializedName("1")
    private final int guestSchoolId;
    @SerializedName("2")
    private final int courseId;
    @SerializedName("3")
    private final int isPrime;
    @SerializedName("4")
    private final String address;
    @SerializedName("5")
    private final int isCoaching;
    @SerializedName("6")
    private final String schoolTitle;
    @SerializedName("7")
    private final double schoolLat;
    @SerializedName("8")
    private final double schoolLan;
    @SerializedName("9")
    private final String courseImageLink;

    public GuestMapOfSchoolsModel(int guestSchoolId, int courseId, int isPrime,
                                  String address, int isCoaching, String schoolTitle,
                                  double schoolLat, double schoolLan, String courseImageLink) {
        this.guestSchoolId = guestSchoolId;
        this.courseId = courseId;
        this.isPrime = isPrime;
        this.address = address;
        this.isCoaching = isCoaching;
        this.schoolTitle = schoolTitle;
        this.schoolLat = schoolLat;
        this.schoolLan = schoolLan;
        this.courseImageLink = courseImageLink;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getIsPrime() {
        return isPrime;
    }

    public String getAddress() {
        return address;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public double getSchoolLat() {
        return schoolLat;
    }

    public double getSchoolLan() {
        return schoolLan;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }
}
