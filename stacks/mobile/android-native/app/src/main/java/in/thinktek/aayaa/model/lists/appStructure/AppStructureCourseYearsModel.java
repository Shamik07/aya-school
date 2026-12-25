package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureCourseYearsModel {
    @SerializedName("1")
    private final int courseYearId;
    @SerializedName("2")
    private final String courseYearTitle;
    @SerializedName("3")
    private final String courseYearDescription;
    @SerializedName("4")
    private final String courseYearAbb;
    @SerializedName("5")
    private final int courseYearHasImage;
    @SerializedName("6")
    private final String courseYearImageLink;
    @SerializedName("7")
    private final int isDeleted;

    @SerializedName("8")
    private final String courseNumberOfSems;
    @SerializedName("9")
    private final String courseTitle;

    @SerializedName("a")
    private final String createdByUserName;

    public AppStructureCourseYearsModel(int courseYearId, String courseYearTitle,
                                        String courseYearDescription, String courseYearAbb,
                                        int courseYearHasImage, String courseYearImageLink,
                                        int isDeleted, String courseNumberOfSems, String courseTitle,
                                        String createdByUserName) {
        this.courseYearId = courseYearId;
        this.courseYearTitle = courseYearTitle;
        this.courseYearDescription = courseYearDescription;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
        this.isDeleted = isDeleted;
        this.courseNumberOfSems = courseNumberOfSems;
        this.courseTitle = courseTitle;
        this.createdByUserName = createdByUserName;
    }

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public String getCourseYearDescription() {
        return courseYearDescription;
    }

    public String getCourseYearAbb() {
        return courseYearAbb;
    }

    public int getCourseYearHasImage() {
        return courseYearHasImage;
    }

    public String getCourseYearImageLink() {
        return courseYearImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCourseNumberOfSems() {
        return courseNumberOfSems;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }
}
