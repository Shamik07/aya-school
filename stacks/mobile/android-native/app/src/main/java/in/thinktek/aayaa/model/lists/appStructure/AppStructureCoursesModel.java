package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureCoursesModel {
    @SerializedName("1")
    private final int courseId;
    @SerializedName("2")
    private final String courseTitle;
    @SerializedName("3")
    private final String courseDescription;
    @SerializedName("4")
    private final String courseAbb;
    @SerializedName("5")
    private final int courseHasImage;
    @SerializedName("6")
    private final String courseImageLink;
    @SerializedName("7")
    private final int numberOfYears;

    @SerializedName("a")
    private final String streamTitle;
    @SerializedName("b")
    private final String createdByUserName;
    @SerializedName("c")
    private final String numberOfSchools;

    public AppStructureCoursesModel(int courseId, String courseTitle, String courseDescription,
                                    String courseAbb, int courseHasImage, String courseImageLink,
                                    int numberOfYears, String streamTitle, String createdByUserName,
                                    String numberOfSchools) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseDescription = courseDescription;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
        this.numberOfYears = numberOfYears;
        this.streamTitle = streamTitle;
        this.createdByUserName = createdByUserName;
        this.numberOfSchools = numberOfSchools;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public String getCourseAbb() {
        return courseAbb;
    }

    public int getCourseHasImage() {
        return courseHasImage;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }

    public int getNumberOfYears() {
        return numberOfYears;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getNumberOfSchools() {
        return numberOfSchools;
    }
}
