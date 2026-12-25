package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamResultsModel {
    @SerializedName("1")
    private final int examMainId;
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
    private final String numberOfPapers;
    @SerializedName("a")
    private final String examStartDate;

    @SerializedName("b")
    private final String divisionName;
    @SerializedName("c")
    private final String divisionAbb;
    @SerializedName("d")
    private final int divisionHasImage;
    @SerializedName("e")
    private final String divisionImageLink;

    @SerializedName("f")
    private final String teacherName;
    @SerializedName("g")
    private final String teacherAbb;
    @SerializedName("h")
    private final int teacherHasImage;
    @SerializedName("i")
    private final String teacherImageLink;

    @SerializedName("j")
    private final int resultState;

    @SerializedName("k")
    private final String firstRankerFirstName;
    @SerializedName("l")
    private final String secondRankerFirstName;
    @SerializedName("m")
    private final String thirdRankerFirstName;

    @SerializedName("n")
    private final String firstRankerLastName;
    @SerializedName("o")
    private final String secondRankerLastName;
    @SerializedName("p")
    private final String thirdRankerLastName;

    @SerializedName("q")
    private final float firstRankerPercentage;
    @SerializedName("r")
    private final float secondRankerPercentage;
    @SerializedName("s")
    private final float thirdRankerPercentage;
    @SerializedName("t")
    private final float averageRankerPercentage;

    @SerializedName("u")
    private final int hasClassTeacher;

    public ExamSectionMainExamResultsModel(int examMainId, String examTitle, String examAbb,
                                           int examHasImage, String examImageLink, String numberOfStudents,
                                           String numberOfChecked, String numberOfCommented, String numberOfPapers,
                                           String examStartDate, String divisionName, String divisionAbb,
                                           int divisionHasImage, String divisionImageLink, String teacherName,
                                           String teacherAbb, int teacherHasImage, String teacherImageLink,
                                           int resultState, String firstRankerFirstName, String secondRankerFirstName,
                                           String thirdRankerFirstName, String firstRankerLastName,
                                           String secondRankerLastName, String thirdRankerLastName,
                                           float firstRankerPercentage, float secondRankerPercentage,
                                           float thirdRankerPercentage, float averageRankerPercentage,
                                           int hasClassTeacher) {
        this.examMainId = examMainId;
        this.examTitle = examTitle;
        this.examAbb = examAbb;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.numberOfStudents = numberOfStudents;
        this.numberOfChecked = numberOfChecked;
        this.numberOfCommented = numberOfCommented;
        this.numberOfPapers = numberOfPapers;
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
        this.firstRankerPercentage = firstRankerPercentage;
        this.secondRankerPercentage = secondRankerPercentage;
        this.thirdRankerPercentage = thirdRankerPercentage;
        this.averageRankerPercentage = averageRankerPercentage;
        this.hasClassTeacher = hasClassTeacher;
    }

    public int getExamMainId() {
        return examMainId;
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

    public String getNumberOfPapers() {
        return numberOfPapers;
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

    public float getFirstRankerPercentage() {
        return firstRankerPercentage;
    }

    public float getSecondRankerPercentage() {
        return secondRankerPercentage;
    }

    public float getThirdRankerPercentage() {
        return thirdRankerPercentage;
    }

    public float getAverageRankerPercentage() {
        return averageRankerPercentage;
    }

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }
}

