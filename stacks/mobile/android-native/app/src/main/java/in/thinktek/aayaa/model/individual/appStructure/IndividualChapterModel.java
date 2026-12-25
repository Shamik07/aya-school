package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualChapterModel {
    @SerializedName("1")
    private final int chapterId;
    @SerializedName("2")
    private final String chapterTitle;
    @SerializedName("3")
    private final String chapterDescription;
    @SerializedName("4")
    private final String chapterPosition;
    @SerializedName("5")
    private final int quizDifficultyGradient;
    @SerializedName("6")
    private final int isDeleted;
    @SerializedName("7")
    private final String createdByUserName;
    @SerializedName("8")
    private final int createdByUserHasImage;
    @SerializedName("9")
    private final String createdByUserImageLink;
    @SerializedName("a")
    private final String createdByUserAbb;
    @SerializedName("b")
    private final String createdByUserSubAccountType;
    @SerializedName("c")
    private final String dateCreated;
    @SerializedName("d")
    private final String dateModified;

    @SerializedName("e")
    private final int subjectId;
    @SerializedName("f")
    private final String subjectTitle;
    @SerializedName("g")
    private final String subjectAbb;
    @SerializedName("h")
    private final int subjectHasImage;
    @SerializedName("i")
    private final String subjectImageLink;

    @SerializedName("j")
    private final int streamId;
    @SerializedName("k")
    private final String streamTitle;
    @SerializedName("l")
    private final String streamAbb;
    @SerializedName("m")
    private final int streamHasImage;
    @SerializedName("n")
    private final String streamImageLink;

    @SerializedName("o")
    private final int courseId;
    @SerializedName("p")
    private final String courseTitle;
    @SerializedName("q")
    private final String courseAbb;
    @SerializedName("r")
    private final int courseHasImage;
    @SerializedName("s")
    private final String courseImageLink;

    @SerializedName("t")
    private final int courseYearId;
    @SerializedName("u")
    private final String courseYearTitle;
    @SerializedName("v")
    private final String courseYearAbb;
    @SerializedName("w")
    private final int courseYearHasImage;
    @SerializedName("x")
    private final String courseYearImageLink;

    @SerializedName("y")
    private final int hasCourseSem;
    @SerializedName("z")
    private final int courseSemId;
    @SerializedName("a1")
    private final String courseSemTitle;
    @SerializedName("a2")
    private final String courseSemAbb;
    @SerializedName("a3")
    private final int courseSemHasImage;
    @SerializedName("a4")
    private final String courseSemImageLink;

    @SerializedName("a5")
    private final int hasCourseUnit;
    @SerializedName("a6")
    private final int courseUnitId;
    @SerializedName("a7")
    private final String courseUnitTitle;
    @SerializedName("a8")
    private final String courseUnitAbb;
    @SerializedName("a9")
    private final int courseUnitHasImage;
    @SerializedName("b1")
    private final String courseUnitImageLink;

    public IndividualChapterModel(int chapterId, String chapterTitle, String chapterDescription, String chapterPosition,
                                  int quizDifficultyGradient, int isDeleted, String createdByUserName, int createdByUserHasImage,
                                  String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                  String dateCreated, String dateModified, int subjectId, String subjectTitle, String subjectAbb,
                                  int subjectHasImage, String subjectImageLink, int streamId, String streamTitle, String streamAbb,
                                  int streamHasImage, String streamImageLink, int courseId, String courseTitle, String courseAbb,
                                  int courseHasImage, String courseImageLink, int courseYearId, String courseYearTitle, String courseYearAbb,
                                  int courseYearHasImage, String courseYearImageLink, int hasCourseSem, int courseSemId, String courseSemTitle,
                                  String courseSemAbb, int courseSemHasImage, String courseSemImageLink, int hasCourseUnit, int courseUnitId,
                                  String courseUnitTitle, String courseUnitAbb, int courseUnitHasImage, String courseUnitImageLink) {
        this.chapterId = chapterId;
        this.chapterTitle = chapterTitle;
        this.chapterDescription = chapterDescription;
        this.chapterPosition = chapterPosition;
        this.quizDifficultyGradient = quizDifficultyGradient;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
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

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public int getQuizDifficultyGradient() {
        return quizDifficultyGradient;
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
