package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExamResultModel {
    @SerializedName("1")
    private final int examResultId;
    @SerializedName("2")
    private final String examTitle;

    @SerializedName("3")
    private final String teacherName;
    @SerializedName("4")
    private final int teacherHasImage;
    @SerializedName("5")
    private final String teacherImageLink;
    @SerializedName("6")
    private final String teacherAbb;

    @SerializedName("7")
    private final String subjectTitle;
    @SerializedName("8")
    private final int resultUploaded;
    @SerializedName("9")
    private final int teacherHasCommented;
    @SerializedName("a")
    private final String teacherCommentTitle;
    @SerializedName("b")
    private final String teacherCommentDescription;

    @SerializedName("c")
    private final int subjectAnswerPaperLinkUploaded;
    @SerializedName("d")
    private final String subjectAnswerPaperLink;
    @SerializedName("e")
    private final int subjectQuestionPaperLinkUploaded;
    @SerializedName("f")
    private final String subjectQuestionPaperLink;
    @SerializedName("g")
    private final int subjectSolutionPaperLinkUploaded;
    @SerializedName("h")
    private final String subjectSolutionPaperLink;

    @SerializedName("i")
    private final int subjectHighestMarks;
    @SerializedName("j")
    private final int subjectLowestMarks;
    @SerializedName("k")
    private final int subjectPassingMarks;
    @SerializedName("l")
    private final int subjectExpectedMarks;
    @SerializedName("m")
    private final int subjectStudentMarks;
    @SerializedName("n")
    private final int subjectAverageMarks;
    @SerializedName("o")
    private final String subjectStudentEvaluationInWords;
    @SerializedName("p")
    private final int subjectMaxMarks;

    @SerializedName("q")
    private final String studentRollNumber;
    @SerializedName("r")
    private final String studentImageLink;
    @SerializedName("s")
    private final String studentUserSubAccountType;
    @SerializedName("t")
    private final String studentAbb;
    @SerializedName("u")
    private final String studentFirstName;
    @SerializedName("v")
    private final String studentLastName;
    @SerializedName("w")
    private final int studentHasImage;
    @SerializedName("x")
    private final String studentRank;

    @SerializedName("y")
    private final int examId;

    public IndividualExamResultModel(int examResultId, String examTitle, String teacherName,
                                     int teacherHasImage, String teacherImageLink,
                                     String teacherAbb, String subjectTitle, int resultUploaded,
                                     int teacherHasCommented, String teacherCommentTitle,
                                     String teacherCommentDescription,
                                     int subjectAnswerPaperLinkUploaded, String subjectAnswerPaperLink,
                                     int subjectQuestionPaperLinkUploaded, String subjectQuestionPaperLink,
                                     int subjectSolutionPaperLinkUploaded, String subjectSolutionPaperLink,
                                     int subjectHighestMarks, int subjectLowestMarks, int subjectPassingMarks,
                                     int subjectExpectedMarks, int subjectStudentMarks, int subjectAverageMarks,
                                     String subjectStudentEvaluationInWords, int subjectMaxMarks,
                                     String studentRollNumber, String studentImageLink, String studentUserSubAccountType,
                                     String studentAbb, String studentFirstName, String studentLastName,
                                     int studentHasImage, String studentRank,
                                     int examId) {
        this.examResultId = examResultId;
        this.examTitle = examTitle;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.subjectTitle = subjectTitle;
        this.resultUploaded = resultUploaded;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherCommentTitle = teacherCommentTitle;
        this.teacherCommentDescription = teacherCommentDescription;
        this.subjectAnswerPaperLinkUploaded = subjectAnswerPaperLinkUploaded;
        this.subjectAnswerPaperLink = subjectAnswerPaperLink;
        this.subjectQuestionPaperLinkUploaded = subjectQuestionPaperLinkUploaded;
        this.subjectQuestionPaperLink = subjectQuestionPaperLink;
        this.subjectSolutionPaperLinkUploaded = subjectSolutionPaperLinkUploaded;
        this.subjectSolutionPaperLink = subjectSolutionPaperLink;
        this.subjectHighestMarks = subjectHighestMarks;
        this.subjectLowestMarks = subjectLowestMarks;
        this.subjectPassingMarks = subjectPassingMarks;
        this.subjectExpectedMarks = subjectExpectedMarks;
        this.subjectStudentMarks = subjectStudentMarks;
        this.subjectAverageMarks = subjectAverageMarks;
        this.subjectStudentEvaluationInWords = subjectStudentEvaluationInWords;
        this.subjectMaxMarks = subjectMaxMarks;
        this.studentRollNumber = studentRollNumber;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentLastName = studentLastName;
        this.studentHasImage = studentHasImage;
        this.studentRank = studentRank;
        this.examId = examId;
    }

    public int getExamResultId() {
        return examResultId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public String getTeacherCommentDescription() {
        return teacherCommentDescription;
    }

    public int getSubjectAnswerPaperLinkUploaded() {
        return subjectAnswerPaperLinkUploaded;
    }

    public String getSubjectAnswerPaperLink() {
        return subjectAnswerPaperLink;
    }

    public int getSubjectQuestionPaperLinkUploaded() {
        return subjectQuestionPaperLinkUploaded;
    }

    public String getSubjectQuestionPaperLink() {
        return subjectQuestionPaperLink;
    }

    public int getSubjectSolutionPaperLinkUploaded() {
        return subjectSolutionPaperLinkUploaded;
    }

    public String getSubjectSolutionPaperLink() {
        return subjectSolutionPaperLink;
    }

    public int getSubjectHighestMarks() {
        return subjectHighestMarks;
    }

    public int getSubjectLowestMarks() {
        return subjectLowestMarks;
    }

    public int getSubjectPassingMarks() {
        return subjectPassingMarks;
    }

    public int getSubjectExpectedMarks() {
        return subjectExpectedMarks;
    }

    public int getSubjectStudentMarks() {
        return subjectStudentMarks;
    }

    public int getSubjectAverageMarks() {
        return subjectAverageMarks;
    }

    public String getSubjectStudentEvaluationInWords() {
        return subjectStudentEvaluationInWords;
    }

    public int getSubjectMaxMarks() {
        return subjectMaxMarks;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentRank() {
        return studentRank;
    }

    public int getExamId() {
        return examId;
    }
}
