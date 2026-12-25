package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestSchoolCourseModel {
    @SerializedName("1")
    private final int courseOfferedId;
    @SerializedName("2")
    private final double courseCost;
    @SerializedName("3")
    private final int isDeleted;

    @SerializedName("4")
    private final String createdByUserName;
    @SerializedName("5")
    private final int createdByUserHasImage;
    @SerializedName("6")
    private final String createdByUserImageLink;
    @SerializedName("7")
    private final String createdByUserAbb;
    @SerializedName("8")
    private final String createdByUserSubAccountType;
    @SerializedName("9")
    private final String dateCreated;
    @SerializedName("a")
    private final String dateModified;

    @SerializedName("b")
    private final int streamId;
    @SerializedName("c")
    private final String streamTitle;
    @SerializedName("d")
    private final String streamAbb;
    @SerializedName("e")
    private final int streamHasImage;
    @SerializedName("f")
    private final String streamImageLink;

    @SerializedName("g")
    private final int courseId;
    @SerializedName("h")
    private final String courseTitle;
    @SerializedName("i")
    private final String courseAbb;
    @SerializedName("j")
    private final int courseHasImage;
    @SerializedName("k")
    private final String courseImageLink;

    public IndividualGuestSchoolCourseModel(int courseOfferedId, double courseCost, int isDeleted, String createdByUserName,
                                            int createdByUserHasImage, String createdByUserImageLink, String createdByUserAbb,
                                            String createdByUserSubAccountType, String dateCreated, String dateModified,
                                            int streamId, String streamTitle, String streamAbb, int streamHasImage,
                                            String streamImageLink, int courseId, String courseTitle, String courseAbb,
                                            int courseHasImage, String courseImageLink) {
        this.courseOfferedId = courseOfferedId;
        this.courseCost = courseCost;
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
    }

    public int getCourseOfferedId() {
        return courseOfferedId;
    }

    public double getCourseCost() {
        return courseCost;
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
}
