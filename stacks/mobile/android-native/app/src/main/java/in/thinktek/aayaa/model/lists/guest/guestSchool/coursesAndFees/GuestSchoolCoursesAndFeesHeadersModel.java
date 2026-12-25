package in.thinktek.aayaa.model.lists.guest.guestSchool.coursesAndFees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesAndFeesHeadersModel {
    @SerializedName("1")
    private final String courseTitle;
    @SerializedName("2")
    private final String courseCost;
    @SerializedName("3")
    private final String lastUpdated;
    @SerializedName("4")
    private final int schoolIsPrime;

    public GuestSchoolCoursesAndFeesHeadersModel(String courseTitle, String courseCost,
                                                 String lastUpdated, int schoolIsPrime) {
        this.courseTitle = courseTitle;
        this.courseCost = courseCost;
        this.lastUpdated = lastUpdated;
        this.schoolIsPrime = schoolIsPrime;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCourseCost() {
        return courseCost;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public int getSchoolIsPrime() {
        return schoolIsPrime;
    }
}
