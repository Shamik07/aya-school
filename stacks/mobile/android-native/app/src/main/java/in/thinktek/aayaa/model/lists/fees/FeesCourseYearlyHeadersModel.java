package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class FeesCourseYearlyHeadersModel {
    @SerializedName("1")
    public String courseYearTitle;
    @SerializedName("2")
    public String courseTitle;
    @SerializedName("3")
    public int iterator;

    public FeesCourseYearlyHeadersModel(String courseYearTitle, String courseTitle, int iterator) {
        this.courseYearTitle = courseYearTitle;
        this.courseTitle = courseTitle;
        this.iterator = iterator;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public int getIterator() {
        return iterator;
    }
}