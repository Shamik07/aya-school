package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandANextExamModel {
    @SerializedName("1")
    private final int examId;
    @SerializedName("2")
    private final String examSubjectTitle;
    @SerializedName("3")
    private final String examSubjectAbb;
    @SerializedName("4")
    private final int examSubjectHasImage;
    @SerializedName("5")
    private final String examSubjectImageLink;
    @SerializedName("6")
    private final String examType;
    @SerializedName("7")
    private final int examMaxScore;
    @SerializedName("8")
    private final int examPassingScore;
    @SerializedName("9")
    private final String examStartTime;
    @SerializedName("a")
    private final String examEndTime;
    @SerializedName("b")
    private final int examDaysLeft;
    @SerializedName("c")
    private final int examHasImage;
    @SerializedName("d")
    private final String examImageLink;
    @SerializedName("e")
    private final String examAbb;
    @SerializedName("f")
    private final String examTitle;
    @SerializedName("g")
    private final String examDescription;
    @SerializedName("h")
    private final int examIsMainExam;
    @SerializedName("i")
    private final String examMainTitle;
    @SerializedName("j")
    private final String examTeacherName;
    @SerializedName("k")
    private final String examTeacherAbb;
    @SerializedName("l")
    private final int examTeacherHasImage;
    @SerializedName("m")
    private final String examTeacherImageLink;
    @SerializedName("n")
    private final String examInTime;
    @SerializedName("z")
    private final int isExam;


    public TandANextExamModel(int examId, String examSubjectTitle, String examSubjectAbb,
                              int examSubjectHasImage, String examSubjectImageLink,
                              String examType, int examMaxScore, int examPassingScore,
                              String examStartTime, String examEndTime, int examDaysLeft,
                              int examHasImage, String examImageLink, String examAbb,
                              String examTitle, String examDescription, int examIsMainExam,
                              String examMainTitle, String examTeacherName, String examTeacherAbb,
                              int examTeacherHasImage, String examTeacherImageLink,
                              String examInTime, int isExam) {
        this.examId = examId;
        this.examSubjectTitle = examSubjectTitle;
        this.examSubjectAbb = examSubjectAbb;
        this.examSubjectHasImage = examSubjectHasImage;
        this.examSubjectImageLink = examSubjectImageLink;
        this.examType = examType;
        this.examMaxScore = examMaxScore;
        this.examPassingScore = examPassingScore;
        this.examStartTime = examStartTime;
        this.examEndTime = examEndTime;
        this.examDaysLeft = examDaysLeft;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.examAbb = examAbb;
        this.examTitle = examTitle;
        this.examDescription = examDescription;
        this.examIsMainExam = examIsMainExam;
        this.examMainTitle = examMainTitle;
        this.examTeacherName = examTeacherName;
        this.examTeacherAbb = examTeacherAbb;
        this.examTeacherHasImage = examTeacherHasImage;
        this.examTeacherImageLink = examTeacherImageLink;
        this.examInTime = examInTime;
        this.isExam = isExam;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamSubjectTitle() {
        return examSubjectTitle;
    }

    public String getExamSubjectAbb() {
        return examSubjectAbb;
    }

    public int getExamSubjectHasImage() {
        return examSubjectHasImage;
    }

    public String getExamSubjectImageLink() {
        return examSubjectImageLink;
    }

    public String getExamType() {
        return examType;
    }

    public int getExamMaxScore() {
        return examMaxScore;
    }

    public int getExamPassingScore() {
        return examPassingScore;
    }

    public String getExamStartTime() {
        return examStartTime;
    }

    public String getExamEndTime() {
        return examEndTime;
    }

    public int getExamDaysLeft() {
        return examDaysLeft;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public String getExamAbb() {
        return examAbb;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public int getExamIsMainExam() {
        return examIsMainExam;
    }

    public String getExamMainTitle() {
        return examMainTitle;
    }

    public String getExamTeacherName() {
        return examTeacherName;
    }

    public String getExamTeacherAbb() {
        return examTeacherAbb;
    }

    public int getExamTeacherHasImage() {
        return examTeacherHasImage;
    }

    public String getExamTeacherImageLink() {
        return examTeacherImageLink;
    }

    public String getExamInTime() {
        return examInTime;
    }

    public int getIsExam() {
        return isExam;
    }
}
