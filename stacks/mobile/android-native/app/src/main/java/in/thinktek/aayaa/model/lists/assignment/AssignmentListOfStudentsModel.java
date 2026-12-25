package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsModel {
    @SerializedName("1")
    private final int assignmentResultId;

    @SerializedName("2")
    private final String studentRollNumber;
    @SerializedName("3")
    private final String studentName;
    @SerializedName("4")
    private final String studentAbb;
    @SerializedName("5")
    private final int studentHasImage;
    @SerializedName("6")
    private final String studentImageLink;
    @SerializedName("7")
    private final String studentUserSubAccountType;

    @SerializedName("8")
    private final int grade;
    @SerializedName("9")
    private final String rank;
    @SerializedName("a")
    private final int completedByStudent;
    @SerializedName("b")
    private final int checkedByTeacher;

    @SerializedName("c")
    private final int teacherHasCommented;
    @SerializedName("d")
    private final String teacherComment;

    @SerializedName("e")
    private final int isPending;
    @SerializedName("f")
    private final int isResubmission;
    @SerializedName("g")
    private final String studentSubmissionLink;
    @SerializedName("h")
    private final int checkedForPlagiarism;
    @SerializedName("i")
    private final String plagiarismResultLink;
    @SerializedName("j")
    private final int plagiarismResult;
    @SerializedName("k")
    private final int attendanceToday;

    public AssignmentListOfStudentsModel(int assignmentResultId, String studentRollNumber, String studentName,
                                         String studentAbb, int studentHasImage, String studentImageLink,
                                         String studentUserSubAccountType, int grade, String rank,
                                         int completedByStudent, int checkedByTeacher, int teacherHasCommented,
                                         String teacherComment, int isPending, int isResubmission,
                                         String studentSubmissionLink, int checkedForPlagiarism,
                                         String plagiarismResultLink, int plagiarismResult,
                                         int attendanceToday) {
        this.assignmentResultId = assignmentResultId;
        this.studentRollNumber = studentRollNumber;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.grade = grade;
        this.rank = rank;
        this.completedByStudent = completedByStudent;
        this.checkedByTeacher = checkedByTeacher;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherComment = teacherComment;
        this.isPending = isPending;
        this.isResubmission = isResubmission;
        this.studentSubmissionLink = studentSubmissionLink;
        this.checkedForPlagiarism = checkedForPlagiarism;
        this.plagiarismResultLink = plagiarismResultLink;
        this.plagiarismResult = plagiarismResult;
        this.attendanceToday = attendanceToday;
    }

    public int getAssignmentResultId() {
        return assignmentResultId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getGrade() {
        return grade;
    }

    public String getRank() {
        return rank;
    }

    public int getCompletedByStudent() {
        return completedByStudent;
    }

    public int getCheckedByTeacher() {
        return checkedByTeacher;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public int getIsPending() {
        return isPending;
    }

    public int getIsResubmission() {
        return isResubmission;
    }

    public String getStudentSubmissionLink() {
        return studentSubmissionLink;
    }

    public int getCheckedForPlagiarism() {
        return checkedForPlagiarism;
    }

    public String getPlagiarismResultLink() {
        return plagiarismResultLink;
    }

    public int getPlagiarismResult() {
        return plagiarismResult;
    }

    public int getAttendanceToday() {
        return attendanceToday;
    }
}

