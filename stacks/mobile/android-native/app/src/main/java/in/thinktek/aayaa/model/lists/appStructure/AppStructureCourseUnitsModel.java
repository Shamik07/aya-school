package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureCourseUnitsModel {
    @SerializedName("1")
    private final int courseUnitId;
    @SerializedName("2")
    private final String courseUnitTitle;
    @SerializedName("3")
    private final String courseUnitDescription;
    @SerializedName("4")
    private final String courseUnitAbb;
    @SerializedName("5")
    private final int courseUnitHasImage;
    @SerializedName("6")
    private final String courseUnitImageLink;
    @SerializedName("7")
    private final int isDeleted;

    @SerializedName("8")
    private final String courseSemTitle;

    @SerializedName("9")
    private final String courseYearTitle;

    @SerializedName("a")
    private final String createdByUserName;

    public AppStructureCourseUnitsModel(int courseUnitId, String courseUnitTitle, String courseUnitDescription,
                                        String courseUnitAbb, int courseUnitHasImage, String courseUnitImageLink,
                                        int isDeleted, String courseSemTitle, String courseYearTitle,
                                        String createdByUserName) {
        this.courseUnitId = courseUnitId;
        this.courseUnitTitle = courseUnitTitle;
        this.courseUnitDescription = courseUnitDescription;
        this.courseUnitAbb = courseUnitAbb;
        this.courseUnitHasImage = courseUnitHasImage;
        this.courseUnitImageLink = courseUnitImageLink;
        this.isDeleted = isDeleted;
        this.courseSemTitle = courseSemTitle;
        this.courseYearTitle = courseYearTitle;
        this.createdByUserName = createdByUserName;
    }

    public int getCourseUnitId() {
        return courseUnitId;
    }

    public String getCourseUnitTitle() {
        return courseUnitTitle;
    }

    public String getCourseUnitDescription() {
        return courseUnitDescription;
    }

    public String getCourseUnitAbb() {
        return courseUnitAbb;
    }

    public int getCourseUnitHasImage() {
        return courseUnitHasImage;
    }

    public String getCourseUnitImageLink() {
        return courseUnitImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCourseSemTitle() {
        return courseSemTitle;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }
}
