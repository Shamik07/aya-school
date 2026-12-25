package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class PracticeExamsModel {
    @SerializedName("1")
    private final int examPracticeId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final String subjectAbb;
    @SerializedName("4")
    private final int subjectHasImage;  
    @SerializedName("5")
    private final String subjectImageLink;

    @SerializedName("6")
    private final String examStartDate;
    @SerializedName("7")
    private final String examFrom;
    @SerializedName("8")
    private final String examTo;
    @SerializedName("9")
    private final int daysLeftForExam;
    @SerializedName("a")
    private final String maxMarks;
    @SerializedName("b")
    private final String passingMarks;
    @SerializedName("c")
    private final String numberOfStudents;

    @SerializedName("d")
    private final String schoolTitle; 
    @SerializedName("e")
    private final int questionPaperIsSet; 
    @SerializedName("f")
    private final String createdByUserName;
    @SerializedName("g")
    private final String numberOfChapters;
    @SerializedName("h")
    private final int studentHasAlreadySignedUpForPracticeExam;
    @SerializedName("i")
    private final String duration;
    @SerializedName("j")
    private final int isExpired;
    @SerializedName("k")
    private final int isPrivate;
    @SerializedName("l")
    private final int isLive;
    @SerializedName("m")
    private final int chaptersAdded;
    @SerializedName("n")
    private final int differenceInMilliSeconds;
    @SerializedName("o")
    private final int isCreator;

    public PracticeExamsModel(int examPracticeId, String subjectTitle, String subjectAbb,
                              int subjectHasImage, String subjectImageLink, String examStartDate,
                              String examFrom, String examTo, int daysLeftForExam, String maxMarks,
                              String passingMarks, String numberOfStudents, String schoolTitle,
                              int questionPaperIsSet, String createdByUserName, String numberOfChapters,
                              int studentHasAlreadySignedUpForPracticeExam, String duration,
                              int isExpired, int isPrivate, int isLive, int chaptersAdded,
                              int differenceInMilliSeconds, int isCreator) {
        this.examPracticeId = examPracticeId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.examStartDate = examStartDate;
        this.examFrom = examFrom;
        this.examTo = examTo;
        this.daysLeftForExam = daysLeftForExam;
        this.maxMarks = maxMarks;
        this.passingMarks = passingMarks;
        this.numberOfStudents = numberOfStudents;
        this.schoolTitle = schoolTitle;
        this.questionPaperIsSet = questionPaperIsSet;
        this.createdByUserName = createdByUserName;
        this.numberOfChapters = numberOfChapters;
        this.studentHasAlreadySignedUpForPracticeExam = studentHasAlreadySignedUpForPracticeExam;
        this.duration = duration;
        this.isExpired = isExpired;
        this.isPrivate = isPrivate;
        this.isLive = isLive;
        this.chaptersAdded = chaptersAdded;
        this.differenceInMilliSeconds = differenceInMilliSeconds;
        this.isCreator = isCreator;
    }

    public int getExamPracticeId() {
        return examPracticeId;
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

    public String getExamStartDate() {
        return examStartDate;
    }

    public String getExamFrom() {
        return examFrom;
    }

    public String getExamTo() {
        return examTo;
    }

    public int getDaysLeftForExam() {
        return daysLeftForExam;
    }

    public String getMaxMarks() {
        return maxMarks;
    }

    public String getPassingMarks() {
        return passingMarks;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public int getQuestionPaperIsSet() {
        return questionPaperIsSet;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getNumberOfChapters() {
        return numberOfChapters;
    }

    public int getStudentHasAlreadySignedUpForPracticeExam() {
        return studentHasAlreadySignedUpForPracticeExam;
    }

    public String getDuration() {
        return duration;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsPrivate() {
        return isPrivate;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getChaptersAdded() {
        return chaptersAdded;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
