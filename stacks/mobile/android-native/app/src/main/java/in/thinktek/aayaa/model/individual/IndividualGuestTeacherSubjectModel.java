package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestTeacherSubjectModel {
    @SerializedName("1")
    private final int guestTeacherSubjectId;
    @SerializedName("2")
    private final int subjectExperience;
    @SerializedName("3")
    private final double salaryPerLecture;
    @SerializedName("4")
    private final int isDeleted;

    @SerializedName("5")
    private final int subjectId;
    @SerializedName("6")
    private final String subjectTitle;
    @SerializedName("7")
    private final String subjectAbb;
    @SerializedName("8")
    private final int subjectHasImage;
    @SerializedName("9")
    private final String subjectImageLink;

    @SerializedName("a")
    private final int streamId;
    @SerializedName("b")
    private final String streamTitle;
    @SerializedName("c")
    private final String streamAbb;
    @SerializedName("d")
    private final int streamHasImage;
    @SerializedName("e")
    private final String streamImageLink;

    @SerializedName("f")
    private final int courseId;
    @SerializedName("g")
    private final String courseTitle;
    @SerializedName("h")
    private final String courseAbb;
    @SerializedName("i")
    private final int courseHasImage;
    @SerializedName("j")
    private final String courseImageLink;

    @SerializedName("k")
    private final int courseYearId;
    @SerializedName("l")
    private final String courseYearTitle;
    @SerializedName("m")
    private final String courseYearAbb;
    @SerializedName("n")
    private final int courseYearHasImage;
    @SerializedName("o")
    private final String courseYearImageLink;

    @SerializedName("p")
    private final int hasCourseSem;
    @SerializedName("q")
    private final int courseSemId;
    @SerializedName("r")
    private final String courseSemTitle;
    @SerializedName("s")
    private final String courseSemAbb;
    @SerializedName("t")
    private final int courseSemHasImage;
    @SerializedName("u")
    private final String courseSemImageLink;

    @SerializedName("v")
    private final int hasCourseUnit;
    @SerializedName("w")
    private final int courseUnitId;
    @SerializedName("x")
    private final String courseUnitTitle;
    @SerializedName("y")
    private final String courseUnitAbb;
    @SerializedName("z")
    private final int courseUnitHasImage;
    @SerializedName("a1")
    private final String courseUnitImageLink;

    public IndividualGuestTeacherSubjectModel(int guestTeacherSubjectId, int subjectExperience, double salaryPerLecture,
                                              int isDeleted, int subjectId, String subjectTitle, String subjectAbb,
                                              int subjectHasImage, String subjectImageLink, int streamId, String streamTitle,
                                              String streamAbb, int streamHasImage, String streamImageLink, int courseId,
                                              String courseTitle, String courseAbb, int courseHasImage, String courseImageLink,
                                              int courseYearId, String courseYearTitle, String courseYearAbb, int courseYearHasImage,
                                              String courseYearImageLink, int hasCourseSem, int courseSemId, String courseSemTitle,
                                              String courseSemAbb, int courseSemHasImage, String courseSemImageLink, int hasCourseUnit,
                                              int courseUnitId, String courseUnitTitle, String courseUnitAbb, int courseUnitHasImage,
                                              String courseUnitImageLink) {
        this.guestTeacherSubjectId = guestTeacherSubjectId;
        this.subjectExperience = subjectExperience;
        this.salaryPerLecture = salaryPerLecture;
        this.isDeleted = isDeleted;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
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
        this.hasCourseSem = hasCourseSem;
        this.courseSemId = courseSemId;
        this.courseSemTitle = courseSemTitle;
        this.courseSemAbb = courseSemAbb;
        this.courseSemHasImage = courseSemHasImage;
        this.courseSemImageLink = courseSemImageLink;
        this.hasCourseUnit = hasCourseUnit;
        this.courseUnitId = courseUnitId;
        this.courseUnitTitle = courseUnitTitle;
        this.courseUnitAbb = courseUnitAbb;
        this.courseUnitHasImage = courseUnitHasImage;
        this.courseUnitImageLink = courseUnitImageLink;
    }

    public int getGuestTeacherSubjectId() {
        return guestTeacherSubjectId;
    }

    public int getSubjectExperience() {
        return subjectExperience;
    }

    public double getSalaryPerLecture() {
        return salaryPerLecture;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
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

    public int getHasCourseSem() {
        return hasCourseSem;
    }

    public int getCourseSemId() {
        return courseSemId;
    }

    public String getCourseSemTitle() {
        return courseSemTitle;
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

    public int getHasCourseUnit() {
        return hasCourseUnit;
    }

    public int getCourseUnitId() {
        return courseUnitId;
    }

    public String getCourseUnitTitle() {
        return courseUnitTitle;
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
}
