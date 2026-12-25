package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureCourseSemsModel {
    @SerializedName("1")
    private final int courseSemId;
    @SerializedName("2")
    private final String courseSemTitle;
    @SerializedName("3")
    private final String courseSemDescription;
    @SerializedName("4")
    private final String courseSemAbb;
    @SerializedName("5")
    private final int courseSemHasImage;
    @SerializedName("6")
    private final String courseSemImageLink;
    @SerializedName("7")
    private final int isDeleted;

    @SerializedName("8")
    private final int courseYearId;
    @SerializedName("9")
    private final String courseYearTitle;

    @SerializedName("a")
    private final int courseId;
    @SerializedName("b")
    private final String courseTitle;
    @SerializedName("c")
    private final int semNumberOfUnits;

    @SerializedName("d")
    private final String createdByUserName;

    public AppStructureCourseSemsModel(int courseSemId, String courseSemTitle, String courseSemDescription,
                                       String courseSemAbb, int courseSemHasImage, String courseSemImageLink,
                                       int isDeleted, int courseYearId, String courseYearTitle,
                                       int courseId, String courseTitle, int semNumberOfUnits,
                                       String createdByUserName) {
        this.courseSemId = courseSemId;
        this.courseSemTitle = courseSemTitle;
        this.courseSemDescription = courseSemDescription;
        this.courseSemAbb = courseSemAbb;
        this.courseSemHasImage = courseSemHasImage;
        this.courseSemImageLink = courseSemImageLink;
        this.isDeleted = isDeleted;
        this.courseYearId = courseYearId;
        this.courseYearTitle = courseYearTitle;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.semNumberOfUnits = semNumberOfUnits;
        this.createdByUserName = createdByUserName;
    }

    public int getCourseSemId() {
        return courseSemId;
    }

    public String getCourseSemTitle() {
        return courseSemTitle;
    }

    public String getCourseSemDescription() {
        return courseSemDescription;
    }

    public String getCourseSemAbb() {
        return courseSemAbb;
    }

    public int getCourseSemHasImage() {
        return courseSemHasImage;
    }

    public String getCourseSemImageLink() {
        return courseSemImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public int getSemNumberOfUnits() {
        return semNumberOfUnits;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }
}
