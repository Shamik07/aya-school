package in.thinktek.aayaa.model.lists.examSection.list.examMain;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultMainExamStudentsListModel {
    @SerializedName("1")
    private final int examMainResultId;
    @SerializedName("2")
    private final String rollNumber;
    @SerializedName("3")
    private final int resultsUploaded;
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
    private final double overall;

    @SerializedName("b")
    private final int teacherHasCommented;
    @SerializedName("c")
    private final String teachersCommentTitle;
    @SerializedName("d")
    private final String teachersCommentDescription;

    @SerializedName("e")
    private final double studentExpectedAverage;
    @SerializedName("f")
    private final String studentEvaluationWords;
    @SerializedName("g")
    private final String studentLastName;

    public ResultMainExamStudentsListModel(int examMainResultId, String rollNumber, int resultsUploaded,
                                           int studentHasImage, String studentImageLink,
                                           String studentAbb, String studentFirstName,
                                           String studentUserSubAccountType, String rank,
                                           double overall, int teacherHasCommented,
                                           String teachersCommentTitle,
                                           String teachersCommentDescription,
                                           double studentExpectedAverage,
                                           String studentEvaluationWords,
                                           String studentLastName) {
        this.examMainResultId = examMainResultId;
        this.rollNumber = rollNumber;
        this.resultsUploaded = resultsUploaded;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.rank = rank;
        this.overall = overall;
        this.teacherHasCommented = teacherHasCommented;
        this.teachersCommentTitle = teachersCommentTitle;
        this.teachersCommentDescription = teachersCommentDescription;
        this.studentExpectedAverage = studentExpectedAverage;
        this.studentEvaluationWords = studentEvaluationWords;
        this.studentLastName = studentLastName;
    }

    public int getExamMainResultId() {
        return examMainResultId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public int getResultsUploaded() {
        return resultsUploaded;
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

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getRank() {
        return rank;
    }

    public double getOverall() {
        return overall;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeachersCommentTitle() {
        return teachersCommentTitle;
    }

    public String getTeachersCommentDescription() {
        return teachersCommentDescription;
    }

    public double getStudentExpectedAverage() {
        return studentExpectedAverage;
    }

    public String getStudentEvaluationWords() {
        return studentEvaluationWords;
    }

    public String getStudentLastName() {
        return studentLastName;
    }
}

