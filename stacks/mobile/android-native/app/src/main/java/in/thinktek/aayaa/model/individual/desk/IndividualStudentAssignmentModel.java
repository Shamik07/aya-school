package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualStudentAssignmentModel {
    @SerializedName("1")
    private final int assignmentId;
    @SerializedName("2")
    private final String assignmentTitle;

    @SerializedName("3")
    private final String questionPaperLink;
    @SerializedName("4")
    private final int maxMarks;
    @SerializedName("5")
    private final int teacherHasCommented;
    @SerializedName("6")
    private final int teacherHasImage;
    @SerializedName("7")
    private final String teacherName;
    @SerializedName("8")
    private final String teacherImageLink;

    @SerializedName("9")
    private final String teacherAbb;
    @SerializedName("a")
    private final String teacherComment;
    @SerializedName("b")
    private final String studentName;
    @SerializedName("c")
    private final String studentRank;
    @SerializedName("d")
    private final int studentMarks;
    @SerializedName("e")
    private final String studentUserSubAccountType;

    @SerializedName("f")
    private final String plagiarismCheckLink;
    @SerializedName("g")
    private final String studentAnswerPaperLink;
    @SerializedName("h")
    private final int answerPaperLinkUploaded;
    @SerializedName("i")
    private final int isChecked;
    @SerializedName("j")
    private final int isResubmission;
    @SerializedName("k")
    private final int completedByStudent;

    @SerializedName("l")
    private final int hasGrading;
    @SerializedName("m")
    private final int hasOnlineSubmission;
    @SerializedName("n")
    private final int assignmentCheckForPlagiarism;
    @SerializedName("o")
    private final int checkedForPlagiarism;
    @SerializedName("p")
    private final int plagiarismResult;

    public IndividualStudentAssignmentModel(int assignmentId, String assignmentTitle,
                                            String questionPaperLink, int maxMarks,
                                            int teacherHasCommented, int teacherHasImage,
                                            String teacherName, String teacherImageLink,
                                            String teacherAbb, String teacherComment, String studentName,
                                            String studentRank, int studentMarks, String studentUserSubAccountType,
                                            String plagiarismCheckLink, String studentAnswerPaperLink,
                                            int answerPaperLinkUploaded, int isChecked, int isResubmission,
                                            int completedByStudent, int hasGrading, int hasOnlineSubmission,
                                            int assignmentCheckForPlagiarism, int checkedForPlagiarism,
                                            int plagiarismResult) {
        this.assignmentId = assignmentId;
        this.assignmentTitle = assignmentTitle;
        this.questionPaperLink = questionPaperLink;
        this.maxMarks = maxMarks;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherHasImage = teacherHasImage;
        this.teacherName = teacherName;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.teacherComment = teacherComment;
        this.studentName = studentName;
        this.studentRank = studentRank;
        this.studentMarks = studentMarks;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.plagiarismCheckLink = plagiarismCheckLink;
        this.studentAnswerPaperLink = studentAnswerPaperLink;
        this.answerPaperLinkUploaded = answerPaperLinkUploaded;
        this.isChecked = isChecked;
        this.isResubmission = isResubmission;
        this.completedByStudent = completedByStudent;
        this.hasGrading = hasGrading;
        this.hasOnlineSubmission = hasOnlineSubmission;
        this.assignmentCheckForPlagiarism = assignmentCheckForPlagiarism;
        this.checkedForPlagiarism = checkedForPlagiarism;
        this.plagiarismResult = plagiarismResult;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public String getQuestionPaperLink() {
        return questionPaperLink;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentRank() {
        return studentRank;
    }

    public int getStudentMarks() {
        return studentMarks;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getPlagiarismCheckLink() {
        return plagiarismCheckLink;
    }

    public String getStudentAnswerPaperLink() {
        return studentAnswerPaperLink;
    }

    public int getAnswerPaperLinkUploaded() {
        return answerPaperLinkUploaded;
    }

    public int getIsChecked() {
        return isChecked;
    }

    public int getIsResubmission() {
        return isResubmission;
    }

    public int getCompletedByStudent() {
        return completedByStudent;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public int getHasOnlineSubmission() {
        return hasOnlineSubmission;
    }

    public int getAssignmentCheckForPlagiarism() {
        return assignmentCheckForPlagiarism;
    }

    public int getCheckedForPlagiarism() {
        return checkedForPlagiarism;
    }

    public int getPlagiarismResult() {
        return plagiarismResult;
    }
}
