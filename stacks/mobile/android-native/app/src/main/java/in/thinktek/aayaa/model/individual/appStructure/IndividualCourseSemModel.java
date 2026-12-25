package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualCourseSemModel {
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
    private final String createdByUserName;
    @SerializedName("9")
    private final int createdByUserHasImage;
    @SerializedName("a")
    private final String createdByUserImageLink;
    @SerializedName("b")
    private final String createdByUserAbb;
    @SerializedName("c")
    private final String createdByUserSubAccountType;
    @SerializedName("d")
    private final String dateCreated;
    @SerializedName("e")
    private final String dateModified;

    @SerializedName("f")
    private final int streamId;
    @SerializedName("g")
    private final String streamTitle;
    @SerializedName("h")
    private final String streamAbb;
    @SerializedName("i")
    private final int streamHasImage;
    @SerializedName("j")
    private final String streamImageLink;

    @SerializedName("k")
    private final int courseId;
    @SerializedName("l")
    private final String courseTitle;
    @SerializedName("m")
    private final String courseAbb;
    @SerializedName("n")
    private final int courseHasImage;
    @SerializedName("o")
    private final String courseImageLink;

    @SerializedName("p")
    private final int courseYearId;
    @SerializedName("q")
    private final String courseYearTitle;
    @SerializedName("r")
    private final String courseYearAbb;
    @SerializedName("s")
    private final int courseYearHasImage;
    @SerializedName("t")
    private final String courseYearImageLink;

    @SerializedName("u")
    private final int hasCourseUnit;
    @SerializedName("v")
    private final int currentCourseUnitId;
    @SerializedName("w")
    private final String currentCourseUnitTitle;
    @SerializedName("x")
    private final String currentCourseUnitAbb;
    @SerializedName("y")
    private final int currentCourseUnitHasImage;
    @SerializedName("z")
    private final String currentCourseUnitImageLink;

    public IndividualCourseSemModel(int courseSemId, String courseSemTitle, String courseSemDescription,
                                    String courseSemAbb, int courseSemHasImage, String courseSemImageLink,
                                    int isDeleted, String createdByUserName, int createdByUserHasImage,
                                    String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                    String dateCreated, String dateModified, int streamId, String streamTitle, String streamAbb,
                                    int streamHasImage, String streamImageLink, int courseId, String courseTitle, String courseAbb,
                                    int courseHasImage, String courseImageLink, int courseYearId, String courseYearTitle,
                                    String courseYearAbb, int courseYearHasImage, String courseYearImageLink, int hasCourseUnit,
                                    int currentCourseUnitId, String currentCourseUnitTitle, String currentCourseUnitAbb,
                                    int currentCourseUnitHasImage, String currentCourseUnitImageLink) {
        this.courseSemId = courseSemId;
        this.courseSemTitle = courseSemTitle;
        this.courseSemDescription = courseSemDescription;
        this.courseSemAbb = courseSemAbb;
        this.courseSemHasImage = courseSemHasImage;
        this.courseSemImageLink = courseSemImageLink;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.streamId = streamId;
        this.streamTitle = streamTitle;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
        this.courseYearId = courseYearId;
        this.courseYearTitle = courseYearTitle;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
        this.hasCourseUnit = hasCourseUnit;
        this.currentCourseUnitId = currentCourseUnitId;
        this.currentCourseUnitTitle = currentCourseUnitTitle;
        this.currentCourseUnitAbb = currentCourseUnitAbb;
        this.currentCourseUnitHasImage = currentCourseUnitHasImage;
        this.currentCourseUnitImageLink = currentCourseUnitImageLink;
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

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getStreamId() {
        return streamId;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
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

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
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

    public int getHasCourseUnit() {
        return hasCourseUnit;
    }

    public int getCurrentCourseUnitId() {
        return currentCourseUnitId;
    }

    public String getCurrentCourseUnitTitle() {
        return currentCourseUnitTitle;
    }

    public String getCurrentCourseUnitAbb() {
        return currentCourseUnitAbb;
    }

    public int getCurrentCourseUnitHasImage() {
        return currentCourseUnitHasImage;
    }

    public String getCurrentCourseUnitImageLink() {
        return currentCourseUnitImageLink;
    }
}
