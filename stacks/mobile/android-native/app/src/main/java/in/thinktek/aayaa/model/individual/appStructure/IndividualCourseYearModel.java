package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualCourseYearModel {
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
    private final int hasCourseSem;
    @SerializedName("q")
    private final int currentCourseSemId;
    @SerializedName("r")
    private final String currentCourseSemTitle;
    @SerializedName("s")
    private final String currentCourseSemAbb;
    @SerializedName("t")
    private final int currentCourseSemHasImage;
    @SerializedName("u")
    private final String currentCourseSemImageLink;

    public IndividualCourseYearModel(int courseYearId, String courseYearTitle, String courseYearDescription,
                                     String courseYearAbb, int courseYearHasImage, String courseYearImageLink,
                                     int isDeleted, String createdByUserName, int createdByUserHasImage,
                                     String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                     String dateCreated, String dateModified, int streamId, String streamTitle, String streamAbb,
                                     int streamHasImage, String streamImageLink, int courseId, String courseTitle, String courseAbb,
                                     int courseHasImage, String courseImageLink, int hasCourseSem, int currentCourseSemId,
                                     String currentCourseSemTitle, String currentCourseSemAbb, int currentCourseSemHasImage,
                                     String currentCourseSemImageLink) {
        this.courseYearId = courseYearId;
        this.courseYearTitle = courseYearTitle;
        this.courseYearDescription = courseYearDescription;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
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
        this.hasCourseSem = hasCourseSem;
        this.currentCourseSemId = currentCourseSemId;
        this.currentCourseSemTitle = currentCourseSemTitle;
        this.currentCourseSemAbb = currentCourseSemAbb;
        this.currentCourseSemHasImage = currentCourseSemHasImage;
        this.currentCourseSemImageLink = currentCourseSemImageLink;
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

    public int getHasCourseSem() {
        return hasCourseSem;
    }

    public int getCurrentCourseSemId() {
        return currentCourseSemId;
    }

    public String getCurrentCourseSemTitle() {
        return currentCourseSemTitle;
    }

    public String getCurrentCourseSemAbb() {
        return currentCourseSemAbb;
    }

    public int getCurrentCourseSemHasImage() {
        return currentCourseSemHasImage;
    }

    public String getCurrentCourseSemImageLink() {
        return currentCourseSemImageLink;
    }
}
