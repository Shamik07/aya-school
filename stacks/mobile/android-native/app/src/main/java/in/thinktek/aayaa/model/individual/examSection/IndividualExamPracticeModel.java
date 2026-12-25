package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExamPracticeModel {
    @SerializedName("1")
    private final int examPracticeId;

    @SerializedName("2")
    private final int schoolId;
    @SerializedName("3")
    private final String schoolName;
    @SerializedName("4")
    private final String schoolAbb;
    @SerializedName("5")
    private final int schoolHasImage;
    @SerializedName("6")
    private final String schoolImageLink;

    @SerializedName("7")
    private final String studentName;
    @SerializedName("8")
    private final String studentUserSubAccountType;
    @SerializedName("9")
    private final int studentHasImage;
    @SerializedName("a")
    private final String studentImageLink;
    @SerializedName("b")
    private final String studentAbb;

    @SerializedName("c")
    private final int isDeleted;
    @SerializedName("d")
    private final int isPrivate;
    @SerializedName("e")
    private final int allChapters;
    @SerializedName("f")
    private final int chaptersAdded;

    @SerializedName("g")
    private final int isLive;
    @SerializedName("h")
    private final int isExpired;

    @SerializedName("i")
    private final String examDate;
    @SerializedName("j")
    private final String startTime;
    @SerializedName("k")
    private final String endTime;

    @SerializedName("l")
    private final int maxMarks;
    @SerializedName("m")
    private final int passingMarks;
    @SerializedName("n")
    private final int questionPaperIsSet;
    @SerializedName("o")
    private final String questionPaperLink;

    @SerializedName("p")
    private final String subjectTitle;
    @SerializedName("q")
    private final int subjectHasImage;
    @SerializedName("r")
    private final String subjectImageLink;
    @SerializedName("s")
    private final String subjectAbb;

    @SerializedName("t")
    private final int highestMarksScored;
    @SerializedName("u")
    private final int averageMarksScored;
    @SerializedName("v")
    private final int lowestMarksScored;

    @SerializedName("w")
    private final String createdByUserName;
    @SerializedName("x")
    private final int createdByUserHasImage;
    @SerializedName("y")
    private final String createdByUserImageLink;
    @SerializedName("z")
    private final String createdByUserAbb;
    @SerializedName("a1")
    private final String createdByUserSubAccountType;
    @SerializedName("a2")
    private final String dateCreated;
    @SerializedName("a3")
    private final String dateModified;
    @SerializedName("a4")
    private final int isCreator;
    @SerializedName("a5")
    private final int examStartTimeMilliseconds;
    @SerializedName("a6")
    private final String solutionPaperLink;
    @SerializedName("a7")
    private final int examPracticeResultId;

    public IndividualExamPracticeModel(int examPracticeId, int schoolId, String schoolName,
                                       String schoolAbb, int schoolHasImage, String schoolImageLink,
                                       String studentName, String studentUserSubAccountType, int studentHasImage,
                                       String studentImageLink, String studentAbb, int isDeleted,
                                       int isPrivate, int allChapters, int chaptersAdded, int isLive,
                                       int isExpired, String examDate, String startTime, String endTime,
                                       int maxMarks, int passingMarks, int questionPaperIsSet,
                                       String questionPaperLink, String subjectTitle, int subjectHasImage,
                                       String subjectImageLink, String subjectAbb, int highestMarksScored,
                                       int averageMarksScored, int lowestMarksScored, String createdByUserName,
                                       int createdByUserHasImage, String createdByUserImageLink, String createdByUserAbb,
                                       String createdByUserSubAccountType, String dateCreated,
                                       String dateModified, int isCreator,  int examStartTimeMilliseconds,
                                       String solutionPaperLink, int examPracticeResultId) {
        this.examPracticeId = examPracticeId;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.studentName = studentName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.isDeleted = isDeleted;
        this.isPrivate = isPrivate;
        this.allChapters = allChapters;
        this.chaptersAdded = chaptersAdded;
        this.isLive = isLive;
        this.isExpired = isExpired;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxMarks = maxMarks;
        this.passingMarks = passingMarks;
        this.questionPaperIsSet = questionPaperIsSet;
        this.questionPaperLink = questionPaperLink;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.highestMarksScored = highestMarksScored;
        this.averageMarksScored = averageMarksScored;
        this.lowestMarksScored = lowestMarksScored;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
        this.examStartTimeMilliseconds = examStartTimeMilliseconds;
        this.solutionPaperLink = solutionPaperLink;
        this.examPracticeResultId = examPracticeResultId;
    }

    public int getExamPracticeId() {
        return examPracticeId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getIsPrivate() {
        return isPrivate;
    }

    public int getAllChapters() {
        return allChapters;
    }

    public int getChaptersAdded() {
        return chaptersAdded;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public String getExamDate() {
        return examDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public int getPassingMarks() {
        return passingMarks;
    }

    public int getQuestionPaperIsSet() {
        return questionPaperIsSet;
    }

    public String getQuestionPaperLink() {
        return questionPaperLink;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getHighestMarksScored() {
        return highestMarksScored;
    }

    public int getAverageMarksScored() {
        return averageMarksScored;
    }

    public int getLowestMarksScored() {
        return lowestMarksScored;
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

    public int getIsCreator() {
        return isCreator;
    }

    public int getExamStartTimeMilliseconds() {
        return examStartTimeMilliseconds;
    }

    public String getSolutionPaperLink() {
        return solutionPaperLink;
    }

    public int getExamPracticeResultId() {
        return examPracticeResultId;
    }
}
