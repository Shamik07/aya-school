package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionResultsModel {
    @SerializedName("1")
    private final int examId;
    @SerializedName("2")
    private final String examTitle;

    @SerializedName("3")
    private final String examAbb;
    @SerializedName("4")
    private final int examHasImage;
    @SerializedName("5")
    private final String examImageLink;

    @SerializedName("6")
    private final String numberOfStudents;
    @SerializedName("7")
    private final String numberOfChecked;
    @SerializedName("8")
    private final String numberOfCommented;

    @SerializedName("9")
    private final int isPartOfMainExam;
    @SerializedName("a")
    private final String mainExamName;

    @SerializedName("b")
    private final String subjectName;
    @SerializedName("c")
    private final String subjectAbb;

    @SerializedName("d")
    private final int examPassingMarks;
    @SerializedName("e")
    private final int examMaximumMarks;

    @SerializedName("f")
    private final String examStartDate;

    @SerializedName("g")
    private final String divisionName;
    @SerializedName("h")
    private final String divisionAbb;
    @SerializedName("i")
    private final int divisionHasImage;
    @SerializedName("j")
    private final String divisionImageLink;

    @SerializedName("k")
    private final String teacherName;
    @SerializedName("l")
    private final String teacherAbb;
    @SerializedName("m")
    private final int teacherHasImage;
    @SerializedName("n")
    private final String teacherImageLink;

    @SerializedName("o")
    private final int resultState;

    @SerializedName("p")
    private final String firstRankerFirstName;
    @SerializedName("q")
    private final String secondRankerFirstName;
    @SerializedName("r")
    private final String thirdRankerFirstName;

    @SerializedName("s")
    private final String firstRankerLastName;
    @SerializedName("t")
    private final String secondRankerLastName;
    @SerializedName("u")
    private final String thirdRankerLastName;

    @SerializedName("v")
    private final int firstRankerScore;
    @SerializedName("w")
    private final int secondRankerScore;
    @SerializedName("x")
    private final int thirdRankerScore;
    @SerializedName("y")
    private final int averageRankerScore;

    public ExamSectionResultsModel(int examId, String examTitle, String examAbb,
                                   int examHasImage, String examImageLink,
                                   String numberOfStudents, String numberOfChecked,
                                   String numberOfCommented, int isPartOfMainExam,
                                   String mainExamName, String subjectName,
                                   String subjectAbb, int examPassingMarks,
                                   int examMaximumMarks, String examStartDate,
                                   String divisionName, String divisionAbb,
                                   int divisionHasImage, String divisionImageLink,
                                   String teacherName, String teacherAbb,
                                   int teacherHasImage, String teacherImageLink,
                                   int resultState, String firstRankerFirstName,
                                   String secondRankerFirstName, String thirdRankerFirstName,
                                   String firstRankerLastName, String secondRankerLastName,
                                   String thirdRankerLastName, int firstRankerScore,
                                   int secondRankerScore, int thirdRankerScore,
                                   int averageRankerScore) {
        this.examId = examId;
        this.examTitle = examTitle;
        this.examAbb = examAbb;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.numberOfStudents = numberOfStudents;
        this.numberOfChecked = numberOfChecked;
        this.numberOfCommented = numberOfCommented;
        this.isPartOfMainExam = isPartOfMainExam;
        this.mainExamName = mainExamName;
        this.subjectName = subjectName;
        this.subjectAbb = subjectAbb;
        this.examPassingMarks = examPassingMarks;
        this.examMaximumMarks = examMaximumMarks;
        this.examStartDate = examStartDate;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.resultState = resultState;
        this.firstRankerFirstName = firstRankerFirstName;
        this.secondRankerFirstName = secondRankerFirstName;
        this.thirdRankerFirstName = thirdRankerFirstName;
        this.firstRankerLastName = firstRankerLastName;
        this.secondRankerLastName = secondRankerLastName;
        this.thirdRankerLastName = thirdRankerLastName;
        this.firstRankerScore = firstRankerScore;
        this.secondRankerScore = secondRankerScore;
        this.thirdRankerScore = thirdRankerScore;
        this.averageRankerScore = averageRankerScore;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getExamAbb() {
        return examAbb;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getNumberOfChecked() {
        return numberOfChecked;
    }

    public String getNumberOfCommented() {
        return numberOfCommented;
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

    public int getExamPassingMarks() {
        return examPassingMarks;
    }

    public int getExamMaximumMarks() {
        return examMaximumMarks;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getResultState() {
        return resultState;
    }

    public String getFirstRankerFirstName() {
        return firstRankerFirstName;
    }

    public String getSecondRankerFirstName() {
        return secondRankerFirstName;
    }

    public String getThirdRankerFirstName() {
        return thirdRankerFirstName;
    }

    public String getFirstRankerLastName() {
        return firstRankerLastName;
    }

    public String getSecondRankerLastName() {
        return secondRankerLastName;
    }

    public String getThirdRankerLastName() {
        return thirdRankerLastName;
    }

    public int getFirstRankerScore() {
        return firstRankerScore;
    }

    public int getSecondRankerScore() {
        return secondRankerScore;
    }

    public int getThirdRankerScore() {
        return thirdRankerScore;
    }

    public int getAverageRankerScore() {
        return averageRankerScore;
    }
}

