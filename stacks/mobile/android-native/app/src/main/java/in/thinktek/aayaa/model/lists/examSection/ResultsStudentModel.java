package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResultsStudentModel {
    @SerializedName("1")
    private final int examResultId;
    @SerializedName("2")
    private final String examTitle;
    @SerializedName("3")
    private final int isExamMain;
    @SerializedName("4")
    private final double obtainedScore;
    @SerializedName("5")
    private final String examMainTitle;
    @SerializedName("6")
    private final String rank;
    @SerializedName("7")
    private final double examPassingMarks;
    @SerializedName("8")
    private final double examMaxScore;
    @SerializedName("9")
    private final int resultUploaded;
    @SerializedName("a")
    private final String examConductedOn;
    @SerializedName("b")
    private final String resultDate;
    @SerializedName("c")
    private final String numberOfStudents;
    @SerializedName("d")
    private final int examResultsUploaded;
    @SerializedName("e")
    private final String numberOfPapers;
    @SerializedName("f")
    private final String subjectTitle;
    @SerializedName("g")
    private final int teacherHasCommented;
    @SerializedName("h")
    private final String teacherCommentTitle;
    @SerializedName("i")
    private final String teacherName;
    @SerializedName("j")
    private final String teacherComment;

    @SerializedName("k")
    private final double examAverageScore;
    @SerializedName("l")
    private final double examHighestScore;
    @SerializedName("m")
    private final double examLowestScore;

    public ResultsStudentModel(int examResultId, String examTitle, int isExamMain,
                               double obtainedScore, String examMainTitle, String rank,
                               double examPassingMarks, double examMaxScore, int resultUploaded,
                               String examConductedOn, String resultDate, String numberOfStudents,
                               int examResultsUploaded, String numberOfPapers, String subjectTitle,
                               int teacherHasCommented, String teacherCommentTitle, String teacherName,
                               String teacherComment, double examAverageScore, double examHighestScore,
                               double examLowestScore) {
        this.examResultId = examResultId;
        this.examTitle = examTitle;
        this.isExamMain = isExamMain;
        this.obtainedScore = obtainedScore;
        this.examMainTitle = examMainTitle;
        this.rank = rank;
        this.examPassingMarks = examPassingMarks;
        this.examMaxScore = examMaxScore;
        this.resultUploaded = resultUploaded;
        this.examConductedOn = examConductedOn;
        this.resultDate = resultDate;
        this.numberOfStudents = numberOfStudents;
        this.examResultsUploaded = examResultsUploaded;
        this.numberOfPapers = numberOfPapers;
        this.subjectTitle = subjectTitle;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherCommentTitle = teacherCommentTitle;
        this.teacherName = teacherName;
        this.teacherComment = teacherComment;
        this.examAverageScore = examAverageScore;
        this.examHighestScore = examHighestScore;
        this.examLowestScore = examLowestScore;
    }

    public int getExamResultId() {
        return examResultId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public int getIsExamMain() {
        return isExamMain;
    }

    public double getObtainedScore() {
        return obtainedScore;
    }

    public String getExamMainTitle() {
        return examMainTitle;
    }

    public String getRank() {
        return rank;
    }

    public double getExamPassingMarks() {
        return examPassingMarks;
    }

    public double getExamMaxScore() {
        return examMaxScore;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public String getExamConductedOn() {
        return examConductedOn;
    }

    public String getResultDate() {
        return resultDate;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public double getExamAverageScore() {
        return examAverageScore;
    }

    public double getExamHighestScore() {
        return examHighestScore;
    }

    public double getExamLowestScore() {
        return examLowestScore;
    }
}
