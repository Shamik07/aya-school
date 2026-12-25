package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamsModel {
    @SerializedName("1")
    private final int examId;
    @SerializedName("2")
    private final String examTitle;
    @SerializedName("3")
    private final String numberOfStudents;
    @SerializedName("4")
    private final int examState;  // Over live upcoming
    @SerializedName("5")
    private final int isPartOfMainExam;
    @SerializedName("6")
    private final String mainExamName;

    @SerializedName("7")
    private final String subjectName;
    @SerializedName("8")
    private final String subjectAbb;
    @SerializedName("9")
    private final int subjectHasImage;
    @SerializedName("a")
    private final String subjectImageLink;

    @SerializedName("b")
    private final String examPassingMarks;
    @SerializedName("c")
    private final String examMaximumMarks;

    @SerializedName("d")
    private final String examFrom; /* Time */
    @SerializedName("e")
    private final String examTo; /* Time */
    @SerializedName("f")
    private final String examStartDate;
    @SerializedName("g")
    private final String numberOfDaysLeft;
    @SerializedName("h")
    private final int paperSet;
    @SerializedName("i")
    private final String createdBy;
    @SerializedName("j")
    private final String examDuration;
    @SerializedName("k")
    private final String examDescription;
    @SerializedName("l")
    private final int examStartTimeMilliseconds;
    @SerializedName("m")
    private final String examTimeTag;
    @SerializedName("n")
    private final String divisionName;

    public ExamSectionExamsModel(int examId, String examTitle, String numberOfStudents,
                                 int examState, int isPartOfMainExam, String mainExamName,
                                 String subjectName, String subjectAbb, int subjectHasImage,
                                 String subjectImageLink, String examPassingMarks,
                                 String examMaximumMarks, String examFrom, String examTo,
                                 String examStartDate, String numberOfDaysLeft, int paperSet,
                                 String createdBy, String examDuration, String examDescription,
                                 int examStartTimeMilliseconds, String examTimeTag,
                                 String divisionName) {
        this.examId = examId;
        this.examTitle = examTitle;
        this.numberOfStudents = numberOfStudents;
        this.examState = examState;
        this.isPartOfMainExam = isPartOfMainExam;
        this.mainExamName = mainExamName;
        this.subjectName = subjectName;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.examPassingMarks = examPassingMarks;
        this.examMaximumMarks = examMaximumMarks;
        this.examFrom = examFrom;
        this.examTo = examTo;
        this.examStartDate = examStartDate;
        this.numberOfDaysLeft = numberOfDaysLeft;
        this.paperSet = paperSet;
        this.createdBy = createdBy;
        this.examDuration = examDuration;
        this.examDescription = examDescription;
        this.examStartTimeMilliseconds = examStartTimeMilliseconds;
        this.examTimeTag = examTimeTag;
        this.divisionName = divisionName;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public int getExamState() {
        return examState;
    }

    public int getIsPartOfMainExam() {
        return isPartOfMainExam;
    }

    public String getMainExamName() {
        return mainExamName;
    }

    public String getSubjectName() {
        return subjectName;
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

    public String getExamPassingMarks() {
        return examPassingMarks;
    }

    public String getExamMaximumMarks() {
        return examMaximumMarks;
    }

    public String getExamFrom() {
        return examFrom;
    }

    public String getExamTo() {
        return examTo;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public String getNumberOfDaysLeft() {
        return numberOfDaysLeft;
    }

    public int getPaperSet() {
        return paperSet;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getExamDuration() {
        return examDuration;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public int getExamStartTimeMilliseconds() {
        return examStartTimeMilliseconds;
    }

    public String getExamTimeTag() {
        return examTimeTag;
    }

    public String getDivisionName() {
        return divisionName;
    }
}

