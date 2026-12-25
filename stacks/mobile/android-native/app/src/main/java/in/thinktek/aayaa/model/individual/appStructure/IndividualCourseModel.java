package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualCourseModel {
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

    public IndividualCourseModel(int courseId, String courseTitle, String courseDescription,
                                 String courseAbb, int courseHasImage, String courseImageLink,
                                 int isDeleted, String createdByUserName, int createdByUserHasImage,
                                 String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                 String dateCreated, String dateModified, int streamId, String streamTitle,
                                 String streamAbb, int streamHasImage, String streamImageLink) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseDescription = courseDescription;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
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
}
