package in.thinktek.aayaa.model.lists.guest;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestListOfSchoolsModel {
    @SerializedName("1")
    private final int guestSchoolId;
    @SerializedName("2")
    private final int schoolHasImage;
    @SerializedName("3")
    private final String schoolImage;
    @SerializedName("4")
    private final String schoolAbb;
    @SerializedName("5")
    private final int courseId;
    @SerializedName("6")
    private final int isPrime;
    @SerializedName("7")
    private final String address;
    @SerializedName("8")
    private final int isCoaching;
    @SerializedName("9")
    private final String schoolTitle;
    @SerializedName("a")
    private final String distanceTag;
    @SerializedName("b")
    private final String courseTitle;

    @SerializedName("c")
    private final String schoolLat;
    @SerializedName("d")
    private final String schoolLng;

    public GuestListOfSchoolsModel(int guestSchoolId, int schoolHasImage, String schoolImage,
                                   String schoolAbb, int courseId, int isPrime,
                                   String address, int isCoaching, String schoolTitle,
                                   String distanceTag, String courseTitle,
                                   String schoolLat, String schoolLng) {
        this.guestSchoolId = guestSchoolId;
        this.schoolHasImage = schoolHasImage;
        this.schoolImage = schoolImage;
        this.schoolAbb = schoolAbb;
        this.courseId = courseId;
        this.isPrime = isPrime;
        this.address = address;
        this.isCoaching = isCoaching;
        this.schoolTitle = schoolTitle;
        this.distanceTag = distanceTag;
        this.courseTitle = courseTitle;
        this.schoolLat = schoolLat;
        this.schoolLng = schoolLng;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImage() {
        return schoolImage;
    }

    public String getSchoolAbb() {
        return schoolAbb;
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

    public String getDistanceTag() {
        return distanceTag;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getSchoolLat() {
        return schoolLat;
    }

    public String getSchoolLng() {
        return schoolLng;
    }
}
