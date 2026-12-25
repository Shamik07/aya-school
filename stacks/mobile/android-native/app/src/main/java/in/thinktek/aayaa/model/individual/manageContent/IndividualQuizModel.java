package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualQuizModel {
    @SerializedName("1")
    private final int questionHasText;
    @SerializedName("2")
    private final String questionText;
    @SerializedName("3")
    private final int questionHasImage;
    @SerializedName("4")
    private final String questionImageLink;
    @SerializedName("5")
    private final int usedCount;

    @SerializedName("6")
    private final int chapterId;
    @SerializedName("7")
    private final String chapterTitle;
    @SerializedName("8")
    private final int chapterPosition;

    @SerializedName("9")
    private final int isDeleted;

    @SerializedName("a")
    private final String createdByUserName;
    @SerializedName("b")
    private final int createdByUserHasImage;
    @SerializedName("c")
    private final String createdByUserImageLink;
    @SerializedName("d")
    private final String createdByUserAbb;
    @SerializedName("e")
    private final String createdByUserSubAccountType;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final String dateModified;

    @SerializedName("h")
    private final int subjectId;
    @SerializedName("i")
    private final String subjectTitle;
    @SerializedName("j")
    private final String subjectAbb;
    @SerializedName("k")
    private final int subjectHasImage;
    @SerializedName("l")
    private final String subjectImageLink;

    @SerializedName("m")
    private final int streamId;
    @SerializedName("n")
    private final String streamTitle;
    @SerializedName("o")
    private final String streamAbb;
    @SerializedName("p")
    private final int streamHasImage;
    @SerializedName("q")
    private final String streamImageLink;

    @SerializedName("r")
    private final int courseId;
    @SerializedName("s")
    private final String courseTitle;
    @SerializedName("t")
    private final String courseAbb;
    @SerializedName("u")
    private final int courseHasImage;
    @SerializedName("v")
    private final String courseImageLink;

    @SerializedName("w")
    private final int courseYearId;
    @SerializedName("x")
    private final String courseYearTitle;
    @SerializedName("y")
    private final String courseYearAbb;
    @SerializedName("z")
    private final int courseYearHasImage;
    @SerializedName("a1")
    private final String courseYearImageLink;

    @SerializedName("a2")
    private final int hasCourseSem;
    @SerializedName("a3")
    private final int courseSemId;
    @SerializedName("a4")
    private final String courseSemTitle;
    @SerializedName("a5")
    private final String courseSemAbb;
    @SerializedName("a6")
    private final int courseSemHasImage;
    @SerializedName("a7")
    private final String courseSemImageLink;

    @SerializedName("a8")
    private final int hasCourseUnit;
    @SerializedName("a9")
    private final int courseUnitId;
    @SerializedName("b1")
    private final String courseUnitTitle;
    @SerializedName("b2")
    private final String courseUnitAbb;
    @SerializedName("b3")
    private final int courseUnitHasImage;
    @SerializedName("b4")
    private final String courseUnitImageLink;

    @SerializedName("b5")
    private final int answeredCorrectlyCount;
    @SerializedName("b6")
    private final int numberOfOptions;
    @SerializedName("b7")
    private final String optionA;
    @SerializedName("b8")
    private final int optionAisAnswer;
    @SerializedName("b9")
    private final String optionB;
    @SerializedName("c1")
    private final int optionBisAnswer;
    @SerializedName("c2")
    private final String optionC;
    @SerializedName("c3")
    private final int optionCisAnswer;
    @SerializedName("c4")
    private final String optionD;
    @SerializedName("c5")
    private final int optionDisAnswer;
    @SerializedName("c6")
    private final int difficulty;

    @SerializedName("c7")
    private final int schoolId;
    @SerializedName("c8")
    private final String schoolTitle;
    @SerializedName("c9")
    private final int schoolHasImage;
    @SerializedName("d1")
    private final String schoolImageLink;
    @SerializedName("d2")
    private final String schoolAbb;

    public IndividualQuizModel(int questionHasText, String questionText, int questionHasImage,
                               String questionImageLink, int usedCount, int chapterId,
                               String chapterTitle, int chapterPosition, int isDeleted,
                               String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                               String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                               String dateModified, int subjectId, String subjectTitle,
                               String subjectAbb, int subjectHasImage, String subjectImageLink,
                               int streamId, String streamTitle, String streamAbb,
                               int streamHasImage, String streamImageLink, int courseId,
                               String courseTitle, String courseAbb, int courseHasImage,
                               String courseImageLink, int courseYearId, String courseYearTitle,
                               String courseYearAbb, int courseYearHasImage, String courseYearImageLink,
                               int hasCourseSem, int courseSemId, String courseSemTitle,
                               String courseSemAbb, int courseSemHasImage, String courseSemImageLink,
                               int hasCourseUnit, int courseUnitId, String courseUnitTitle,
                               String courseUnitAbb, int courseUnitHasImage, String courseUnitImageLink,
                               int answeredCorrectlyCount, int numberOfOptions, String optionA,
                               int optionAisAnswer, String optionB, int optionBisAnswer,
                               String optionC, int optionCisAnswer, String optionD,
                               int optionDisAnswer, int difficulty, int schoolId,
                               String schoolTitle, int schoolHasImage, String schoolImageLink,
                               String schoolAbb) {
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.usedCount = usedCount;
        this.chapterId = chapterId;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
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
        this.answeredCorrectlyCount = answeredCorrectlyCount;
        this.numberOfOptions = numberOfOptions;
        this.optionA = optionA;
        this.optionAisAnswer = optionAisAnswer;
        this.optionB = optionB;
        this.optionBisAnswer = optionBisAnswer;
        this.optionC = optionC;
        this.optionCisAnswer = optionCisAnswer;
        this.optionD = optionD;
        this.optionDisAnswer = optionDisAnswer;
        this.difficulty = difficulty;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolAbb = schoolAbb;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public int getChapterPosition() {
        return chapterPosition;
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

    public int getAnsweredCorrectlyCount() {
        return answeredCorrectlyCount;
    }

    public int getNumberOfOptions() {
        return numberOfOptions;
    }

    public String getOptionA() {
        return optionA;
    }

    public int getOptionAisAnswer() {
        return optionAisAnswer;
    }

    public String getOptionB() {
        return optionB;
    }

    public int getOptionBisAnswer() {
        return optionBisAnswer;
    }

    public String getOptionC() {
        return optionC;
    }

    public int getOptionCisAnswer() {
        return optionCisAnswer;
    }

    public String getOptionD() {
        return optionD;
    }

    public int getOptionDisAnswer() {
        return optionDisAnswer;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }
}
