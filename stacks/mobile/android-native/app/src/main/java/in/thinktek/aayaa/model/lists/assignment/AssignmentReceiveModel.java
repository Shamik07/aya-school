package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentReceiveModel {
    @SerializedName("1")
    private final int assignmentId;
    @SerializedName("2")
    public int subjectHasImage;
    @SerializedName("3")
    public String subjectImageLink;
    @SerializedName("4")
    public String subjectAbb;
    @SerializedName("5")
    public String subjectTitle;
    @SerializedName("6")
    public String assignmentTitle;
    @SerializedName("7")
    public String assignmentDescription;

    @SerializedName("8")
    public String assignmentStartDate;
    @SerializedName("9")
    public String assignmentExpiryDate;
    @SerializedName("a")
    public int assignmentHasStudentOnlineSubmission;
    @SerializedName("b")
    public int assignmentIsExpired;
    @SerializedName("c")
    public int assignmentIsClosed;
    @SerializedName("d")
    public int hasGrading;
    @SerializedName("e")
    public String rank;
    @SerializedName("f")
    public int grade;

    @SerializedName("g")
    public int passingGrade;
    @SerializedName("h")
    public int maxGrade;
    @SerializedName("i")
    public String gradeMessage;

    @SerializedName("j")
    public int completedByStudent;
    @SerializedName("k")
    public int checkedByTeacher;
    @SerializedName("l")
    public int teacherHasCommented;
    @SerializedName("m")
    public String teacherComment;
    @SerializedName("n")
    public int isPending;
    @SerializedName("o")
    public int isResubmission;
    @SerializedName("p")
    public String studentSubmissionLink;
    @SerializedName("q")
    public String timeStamp;
    @SerializedName("r")
    public int assignmentHeader;
    @SerializedName("s")
    public String assignmentLink;
    @SerializedName("t")
    public int assignmentResultId;

    public AssignmentReceiveModel(int assignmentId, int subjectHasImage, String subjectImageLink,
                                  String subjectAbb, String subjectTitle, String assignmentTitle,
                                  String assignmentDescription, String assignmentStartDate,
                                  String assignmentExpiryDate, int assignmentHasStudentOnlineSubmission,
                                  int assignmentIsExpired, int assignmentIsClosed, int hasGrading,
                                  String rank, int grade, int passingGrade, int maxGrade, String gradeMessage,
                                  int completedByStudent, int checkedByTeacher, int teacherHasCommented,
                                  String teacherComment, int isPending, int isResubmission,
                                  String studentSubmissionLink, String timeStamp,
                                  int assignmentHeader, String assignmentLink, int assignmentResultId) {
        this.assignmentId = assignmentId;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.subjectTitle = subjectTitle;
        this.assignmentTitle = assignmentTitle;
        this.assignmentDescription = assignmentDescription;
        this.assignmentStartDate = assignmentStartDate;
        this.assignmentExpiryDate = assignmentExpiryDate;
        this.assignmentHasStudentOnlineSubmission = assignmentHasStudentOnlineSubmission;
        this.assignmentIsExpired = assignmentIsExpired;
        this.assignmentIsClosed = assignmentIsClosed;
        this.hasGrading = hasGrading;
        this.rank = rank;
        this.grade = grade;
        this.passingGrade = passingGrade;
        this.maxGrade = maxGrade;
        this.gradeMessage = gradeMessage;
        this.completedByStudent = completedByStudent;
        this.checkedByTeacher = checkedByTeacher;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherComment = teacherComment;
        this.isPending = isPending;
        this.isResubmission = isResubmission;
        this.studentSubmissionLink = studentSubmissionLink;
        this.timeStamp = timeStamp;
        this.assignmentHeader = assignmentHeader;
        this.assignmentLink = assignmentLink;
        this.assignmentResultId = assignmentResultId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public String getAssignmentDescription() {
        return assignmentDescription;
    }

    public String getAssignmentStartDate() {
        return assignmentStartDate;
    }

    public String getAssignmentExpiryDate() {
        return assignmentExpiryDate;
    }

    public int getAssignmentHasStudentOnlineSubmission() {
        return assignmentHasStudentOnlineSubmission;
    }

    public int getAssignmentIsExpired() {
        return assignmentIsExpired;
    }

    public int getAssignmentIsClosed() {
        return assignmentIsClosed;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public String getRank() {
        return rank;
    }

    public int getGrade() {
        return grade;
    }

    public int getPassingGrade() {
        return passingGrade;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public String getGradeMessage() {
        return gradeMessage;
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

    public String getTimeStamp() {
        return timeStamp;
    }

    public int getAssignmentHeader() {
        return assignmentHeader;
    }

    public String getAssignmentLink() {
        return assignmentLink;
    }

    public int getAssignmentResultId() {
        return assignmentResultId;
    }
}
