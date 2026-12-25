package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExamPracticeResultModel {
    @SerializedName("1")
    private final int examPracticeResultId;
    @SerializedName("2")
    private final int resultUploadCompleted;

    @SerializedName("3")
    private final String subjectTitle;
    @SerializedName("4")
    private final int resultUploaded;
    @SerializedName("5")
    private final int teacherHasCommented;
    @SerializedName("6")
    private final String teacherCommentTitle;
    @SerializedName("7")
    private final String teacherCommentDescription;

    @SerializedName("8")
    private final String subjectQuestionPaperLink;
    @SerializedName("9")
    private final String subjectSolutionPaperLink;

    @SerializedName("a")
    private final int subjectHighestMarks;
    @SerializedName("b")
    private final int subjectLowestMarks;
    @SerializedName("c")
    private final int subjectPassingMarks;
    @SerializedName("d")
    private final int subjectStudentMarks;
    @SerializedName("e")
    private final int subjectAverageMarks;
    @SerializedName("f")
    private final int subjectMaxMarks;

    @SerializedName("g")
    private final String studentImageLink;
    @SerializedName("h")
    private final String studentUserSubAccountType;
    @SerializedName("i")
    private final String studentAbb;
    @SerializedName("j")
    private final String studentFirstName;
    @SerializedName("k")
    private final String studentLastName;
    @SerializedName("l")
    private final int studentHasImage;
    @SerializedName("m")
    private final String studentRank;

    @SerializedName("n")
    private final int examPracticeId;

    @SerializedName("o")
    private final int isExpired;
    @SerializedName("p")
    private final int isLive;

    public IndividualExamPracticeResultModel(int examPracticeResultId, int resultUploadCompleted, String subjectTitle,
                                             int resultUploaded, int teacherHasCommented, String teacherCommentTitle,
                                             String teacherCommentDescription, String subjectQuestionPaperLink,
                                             String subjectSolutionPaperLink, int subjectHighestMarks, int subjectLowestMarks,
                                             int subjectPassingMarks, int subjectStudentMarks, int subjectAverageMarks,
                                             int subjectMaxMarks, String studentImageLink, String studentUserSubAccountType,
                                             String studentAbb, String studentFirstName, String studentLastName,
                                             int studentHasImage, String studentRank, int examPracticeId,
                                             int isExpired, int isLive) {
        this.examPracticeResultId = examPracticeResultId;
        this.resultUploadCompleted = resultUploadCompleted;
        this.subjectTitle = subjectTitle;
        this.resultUploaded = resultUploaded;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherCommentTitle = teacherCommentTitle;
        this.teacherCommentDescription = teacherCommentDescription;
        this.subjectQuestionPaperLink = subjectQuestionPaperLink;
        this.subjectSolutionPaperLink = subjectSolutionPaperLink;
        this.subjectHighestMarks = subjectHighestMarks;
        this.subjectLowestMarks = subjectLowestMarks;
        this.subjectPassingMarks = subjectPassingMarks;
        this.subjectStudentMarks = subjectStudentMarks;
        this.subjectAverageMarks = subjectAverageMarks;
        this.subjectMaxMarks = subjectMaxMarks;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentLastName = studentLastName;
        this.studentHasImage = studentHasImage;
        this.studentRank = studentRank;
        this.examPracticeId = examPracticeId;
        this.isExpired = isExpired;
        this.isLive = isLive;
    }

    public int getExamPracticeResultId() {
        return examPracticeResultId;
    }

    public int getResultUploadCompleted() {
        return resultUploadCompleted;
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

    public String getSubjectQuestionPaperLink() {
        return subjectQuestionPaperLink;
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

    public int getSubjectStudentMarks() {
        return subjectStudentMarks;
    }

    public int getSubjectAverageMarks() {
        return subjectAverageMarks;
    }

    public int getSubjectMaxMarks() {
        return subjectMaxMarks;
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

    public int getExamPracticeId() {
        return examPracticeId;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsLive() {
        return isLive;
    }
}
