package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamsModel {
    @SerializedName("1")
    private final int examMainId;
    @SerializedName("2")
    private final int examState;

    @SerializedName("3")
    private final String examMaxScore;
    @SerializedName("4")
    private final String examPassingScore;

    @SerializedName("5")
    private final String examTitle;
    @SerializedName("6")
    private final String examDescription;

    @SerializedName("7")
    private final int daysLeft;
    @SerializedName("8")
    private final String examStartDate;
    @SerializedName("9")
    private final String examEndDate;

    @SerializedName("a")
    private final String examMainAbb;
    @SerializedName("b")
    private final int examMainHasImage;
    @SerializedName("c")
    private final String examMainImageLink;

    @SerializedName("d")
    private final int differenceInMilliSeconds;

    @SerializedName("e")
    private final String numberOfExams;
    @SerializedName("f")
    private final String numberOfExamsLeft;
    @SerializedName("g")
    private final String nextExamDate;
    @SerializedName("h")
    private final String nextExamTitle;
    @SerializedName("i")
    private final String examInTime;

    @SerializedName("j")
    private final String schoolDivName;
    @SerializedName("k")
    private final String schoolDivAbb;
    @SerializedName("l")
    private final int schoolDivHasImage;
    @SerializedName("m")
    private final String schoolDivImageLink;

    public ExamSectionMainExamsModel(int examMainId, int examState, String examMaxScore,
                                     String examPassingScore, String examTitle,
                                     String examDescription, int daysLeft,
                                     String examStartDate, String examEndDate,
                                     String examMainAbb, int examMainHasImage,
                                     String examMainImageLink, int differenceInMilliSeconds,
                                     String numberOfExams, String numberOfExamsLeft,
                                     String nextExamDate, String nextExamTitle,
                                     String examInTime, String schoolDivName,
                                     String schoolDivAbb, int schoolDivHasImage,
                                     String schoolDivImageLink) {
        this.examMainId = examMainId;
        this.examState = examState;
        this.examMaxScore = examMaxScore;
        this.examPassingScore = examPassingScore;
        this.examTitle = examTitle;
        this.examDescription = examDescription;
        this.daysLeft = daysLeft;
        this.examStartDate = examStartDate;
        this.examEndDate = examEndDate;
        this.examMainAbb = examMainAbb;
        this.examMainHasImage = examMainHasImage;
        this.examMainImageLink = examMainImageLink;
        this.differenceInMilliSeconds = differenceInMilliSeconds;
        this.numberOfExams = numberOfExams;
        this.numberOfExamsLeft = numberOfExamsLeft;
        this.nextExamDate = nextExamDate;
        this.nextExamTitle = nextExamTitle;
        this.examInTime = examInTime;
        this.schoolDivName = schoolDivName;
        this.schoolDivAbb = schoolDivAbb;
        this.schoolDivHasImage = schoolDivHasImage;
        this.schoolDivImageLink = schoolDivImageLink;
    }

    public int getExamMainId() {
        return examMainId;
    }

    public int getExamState() {
        return examState;
    }

    public String getExamMaxScore() {
        return examMaxScore;
    }

    public String getExamPassingScore() {
        return examPassingScore;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public int getDaysLeft() {
        return daysLeft;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public String getExamEndDate() {
        return examEndDate;
    }

    public String getExamMainAbb() {
        return examMainAbb;
    }

    public int getExamMainHasImage() {
        return examMainHasImage;
    }

    public String getExamMainImageLink() {
        return examMainImageLink;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public String getNumberOfExams() {
        return numberOfExams;
    }

    public String getNumberOfExamsLeft() {
        return numberOfExamsLeft;
    }

    public String getNextExamDate() {
        return nextExamDate;
    }

    public String getNextExamTitle() {
        return nextExamTitle;
    }

    public String getExamInTime() {
        return examInTime;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public String getSchoolDivAbb() {
        return schoolDivAbb;
    }

    public int getSchoolDivHasImage() {
        return schoolDivHasImage;
    }

    public String getSchoolDivImageLink() {
        return schoolDivImageLink;
    }
}

