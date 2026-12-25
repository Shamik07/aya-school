package in.thinktek.aayaa.model.lists.examSection.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ExamMainStudentModel {
    @SerializedName("1")
    private final int examMainId;
    @SerializedName("2")
    private final int examState;  // Over live upcoming

    @SerializedName("3")
    private final int examMainMaxScore;  // Over live upcoming
    @SerializedName("4")
    private final int examMainPassingScore;  // Over live upcoming

    @SerializedName("5")
    private final String examTitle;
    @SerializedName("6")
    private final String examDescription;

    @SerializedName("7")
    private final String numberOfDaysLeft;
    @SerializedName("8")
    private final String examFrom;
    @SerializedName("9")
    private final String examTo;

    @SerializedName("a")
    private final String examMainAbb;
    @SerializedName("b")
    private final int examMainHasImage;
    @SerializedName("c")
    private final String examMainImageLink;

    @SerializedName("d")
    private final int examStartTimeMilliseconds;

    @SerializedName("e")
    private final String numberOfPapers;
    @SerializedName("f")
    private final String numberOfPapersLeft;
    @SerializedName("g")
    private final String nextPaperDate;
    @SerializedName("h")
    private final String nextPaperTitle;
    @SerializedName("i")
    private final String timeStamp;

    public ExamMainStudentModel(int examMainId, int examState, int examMainMaxScore,
                                int examMainPassingScore, String examTitle,
                                String examDescription, String numberOfDaysLeft,
                                String examFrom, String examTo, String examMainAbb,
                                int examMainHasImage, String examMainImageLink,
                                int examStartTimeMilliseconds, String numberOfPapers,
                                String numberOfPapersLeft, String nextPaperDate,
                                String nextPaperTitle, String timeStamp) {
        this.examMainId = examMainId;
        this.examState = examState;
        this.examMainMaxScore = examMainMaxScore;
        this.examMainPassingScore = examMainPassingScore;
        this.examTitle = examTitle;
        this.examDescription = examDescription;
        this.numberOfDaysLeft = numberOfDaysLeft;
        this.examFrom = examFrom;
        this.examTo = examTo;
        this.examMainAbb = examMainAbb;
        this.examMainHasImage = examMainHasImage;
        this.examMainImageLink = examMainImageLink;
        this.examStartTimeMilliseconds = examStartTimeMilliseconds;
        this.numberOfPapers = numberOfPapers;
        this.numberOfPapersLeft = numberOfPapersLeft;
        this.nextPaperDate = nextPaperDate;
        this.nextPaperTitle = nextPaperTitle;
        this.timeStamp = timeStamp;
    }

    public int getExamMainId() {
        return examMainId;
    }

    public int getExamState() {
        return examState;
    }

    public int getExamMainMaxScore() {
        return examMainMaxScore;
    }

    public int getExamMainPassingScore() {
        return examMainPassingScore;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public String getNumberOfDaysLeft() {
        return numberOfDaysLeft;
    }

    public String getExamFrom() {
        return examFrom;
    }

    public String getExamTo() {
        return examTo;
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

    public int getExamStartTimeMilliseconds() {
        return examStartTimeMilliseconds;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public String getNumberOfPapersLeft() {
        return numberOfPapersLeft;
    }

    public String getNextPaperDate() {
        return nextPaperDate;
    }

    public String getNextPaperTitle() {
        return nextPaperTitle;
    }

    public String getTimeStamp() {
        return timeStamp;
    }
}
