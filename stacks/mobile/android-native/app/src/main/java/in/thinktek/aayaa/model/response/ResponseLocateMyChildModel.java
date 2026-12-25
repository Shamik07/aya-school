package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseLocateMyChildModel {
    @SerializedName("location_exists")
    private final int locationExists;
    @SerializedName("last_updated")
    private final String lastUpdated;

    @SerializedName("name")
    private final String studentName;
    @SerializedName("image")
    private final String imageLink;

    @SerializedName("in_school")
    private final boolean inSchool;

    @SerializedName("lat")
    private final double studentLat;
    @SerializedName("lan")
    private final double studentLan;

    public ResponseLocateMyChildModel(int locationExists, String lastUpdated, String studentName,
                                      String imageLink, boolean inSchool, double studentLat,
                                      double studentLan) {
        this.locationExists = locationExists;
        this.lastUpdated = lastUpdated;
        this.studentName = studentName;
        this.imageLink = imageLink;
        this.inSchool = inSchool;
        this.studentLat = studentLat;
        this.studentLan = studentLan;
    }

    public int getLocationExists() {
        return locationExists;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getImageLink() {
        return imageLink;
    }

    public boolean isInSchool() {
        return inSchool;
    }

    public double getStudentLat() {
        return studentLat;
    }

    public double getStudentLan() {
        return studentLan;
    }
}
