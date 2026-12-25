package in.thinktek.aayaa.model.lists.examSection.list.exam;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultExamStudentsListModel {
    @SerializedName("1")
    private final int examResultId;
    @SerializedName("2")
    private final String rollNumber;
    @SerializedName("3")
    private final int resultUploaded;

    @SerializedName("4")
    private final int studentHasImage;
    @SerializedName("5")
    private final String studentImageLink;
    @SerializedName("6")
    private final String studentAbb;
    @SerializedName("7")
    private final String studentFirstName;
    @SerializedName("8")
    private final String studentUserSubAccountType;

    @SerializedName("9")
    private final String rank;
    @SerializedName("a")
    private final double obtainedScore;

    @SerializedName("b")
    private final int teacherHasCommented;
    @SerializedName("c")
    private final String teacherComment;
    @SerializedName("d")
    private final String teacherCommentTitle;

    @SerializedName("e")
    private final int studentPaperLinkAttached;
    @SerializedName("f")
    private final String studentPaperLink;
    @SerializedName("g")
    private final int studentExpectedAverage;
    @SerializedName("h")
    private final String studentEvaluationWords;
    @SerializedName("i")
    private final String studentLastName;

    public ResultExamStudentsListModel(int examResultId, String rollNumber, int resultUploaded,
                                       int studentHasImage, String studentImageLink,
                                       String studentAbb, String studentFirstName,
                                       String studentUserSubAccountType, String rank,
                                       double obtainedScore, int teacherHasCommented,
                                       String teacherComment, String teacherCommentTitle,
                                       int studentPaperLinkAttached, String studentPaperLink,
                                       int studentExpectedAverage, String studentEvaluationWords,
                                       String studentLastName) {
        this.examResultId = examResultId;
        this.rollNumber = rollNumber;
        this.resultUploaded = resultUploaded;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.rank = rank;
        this.obtainedScore = obtainedScore;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherComment = teacherComment;
        this.teacherCommentTitle = teacherCommentTitle;
        this.studentPaperLinkAttached = studentPaperLinkAttached;
        this.studentPaperLink = studentPaperLink;
        this.studentExpectedAverage = studentExpectedAverage;
        this.studentEvaluationWords = studentEvaluationWords;
        this.studentLastName = studentLastName;
    }

    public int getExamResultId() {
        return examResultId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public int getResultUploaded() {
        return resultUploaded;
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

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getRank() {
        return rank;
    }

    public double getObtainedScore() {
        return obtainedScore;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public int getStudentPaperLinkAttached() {
        return studentPaperLinkAttached;
    }

    public String getStudentPaperLink() {
        return studentPaperLink;
    }

    public int getStudentExpectedAverage() {
        return studentExpectedAverage;
    }

    public String getStudentEvaluationWords() {
        return studentEvaluationWords;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }
}

