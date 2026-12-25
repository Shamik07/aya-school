package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSubjectModel {
    @SerializedName("1")
    private final int subjectId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final String subjectDescription;
    @SerializedName("4")
    private final String subjectAbb;
    @SerializedName("5")
    private final int subjectHasImage;
    @SerializedName("6")
    private final String subjectImageLink;
    @SerializedName("7")
    private final int isDeleted;
    @SerializedName("8")
    private final int isOptional;

    @SerializedName("9")
    private final String createdByUserName;
    @SerializedName("a")
    private final int createdByUserHasImage;
    @SerializedName("b")
    private final String createdByUserImageLink;
    @SerializedName("c")
    private final String createdByUserAbb;
    @SerializedName("d")
    private final String createdByUserSubAccountType;
    @SerializedName("e")
    private final String dateCreated;
    @SerializedName("f")
    private final String dateModified;

    @SerializedName("g")
    private final int streamId;
    @SerializedName("h")
    private final String streamTitle;
    @SerializedName("i")
    private final String streamAbb;
    @SerializedName("j")
    private final int streamHasImage;
    @SerializedName("k")
    private final String streamImageLink;

    @SerializedName("l")
    private final int courseId;
    @SerializedName("m")
    private final String courseTitle;
    @SerializedName("n")
    private final String courseAbb;
    @SerializedName("o")
    private final int courseHasImage;
    @SerializedName("p")
    private final String courseImageLink;

    @SerializedName("q")
    private final int courseYearId;
    @SerializedName("r")
    private final String courseYearTitle;
    @SerializedName("s")
    private final String courseYearAbb;
    @SerializedName("t")
    private final int courseYearHasImage;
    @SerializedName("u")
    private final String courseYearImageLink;

    @SerializedName("v")
    private final int hasCourseSem;
    @SerializedName("w")
    private final int courseSemId;
    @SerializedName("x")
    private final String courseSemTitle;
    @SerializedName("y")
    private final String courseSemAbb;
    @SerializedName("z")
    private final int courseSemHasImage;
    @SerializedName("a1")
    private final String courseSemImageLink;

    @SerializedName("a2")
    private final int hasCourseUnit;
    @SerializedName("a3")
    private final int courseUnitId;
    @SerializedName("a4")
    private final String courseUnitTitle;
    @SerializedName("a5")
    private final String courseUnitAbb;
    @SerializedName("a6")
    private final int courseUnitHasImage;
    @SerializedName("a7")
    private final String courseUnitImageLink;

    @SerializedName("a8")
    private final int quizDifficultyGradient;
    @SerializedName("a9")
    private final double aayaaExamAverage;
    @SerializedName("b1")
    private final double aayaaExamHigh;
    @SerializedName("b2")
    private final double aayaaExamLow;

    public IndividualSubjectModel(int subjectId, String subjectTitle, String subjectDescription,
                                  String subjectAbb, int subjectHasImage, String subjectImageLink,
                                  int isDeleted, int isOptional, String createdByUserName,
                                  int createdByUserHasImage, String createdByUserImageLink,
                                  String createdByUserAbb, String createdByUserSubAccountType,
                                  String dateCreated, String dateModified, int streamId, String streamTitle,
                                  String streamAbb, int streamHasImage, String streamImageLink, int courseId,
                                  String courseTitle, String courseAbb, int courseHasImage, String courseImageLink,
                                  int courseYearId, String courseYearTitle, String courseYearAbb, int courseYearHasImage,
                                  String courseYearImageLink, int hasCourseSem, int courseSemId, String courseSemTitle,
                                  String courseSemAbb, int courseSemHasImage, String courseSemImageLink, int hasCourseUnit,
                                  int courseUnitId, String courseUnitTitle, String courseUnitAbb, int courseUnitHasImage,
                                  String courseUnitImageLink, int quizDifficultyGradient, double aayaaExamAverage,
                                  double aayaaExamHigh, double aayaaExamLow) {
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectDescription = subjectDescription;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.isDeleted = isDeleted;
        this.isOptional = isOptional;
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
        this.quizDifficultyGradient = quizDifficultyGradient;
        this.aayaaExamAverage = aayaaExamAverage;
        this.aayaaExamHigh = aayaaExamHigh;
        this.aayaaExamLow = aayaaExamLow;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectDescription() {
        return subjectDescription;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getIsOptional() {
        return isOptional;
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

    public int getQuizDifficultyGradient() {
        return quizDifficultyGradient;
    }

    public double getAayaaExamAverage() {
        return aayaaExamAverage;
    }

    public double getAayaaExamHigh() {
        return aayaaExamHigh;
    }

    public double getAayaaExamLow() {
        return aayaaExamLow;
    }
}
