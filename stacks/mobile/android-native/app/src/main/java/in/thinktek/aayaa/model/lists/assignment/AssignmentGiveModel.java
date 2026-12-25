package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class AssignmentGiveModel {
    @SerializedName("1")
    private final int assignmentId;
    @SerializedName("2")
    private final int subjectHasImage;
    @SerializedName("3")
    private final String subjectImageLink;
    @SerializedName("4")
    private final String subjectAbb;
    @SerializedName("5")
    private final String subjectTitle;
    @SerializedName("6")
    private final String assignmentTitle;
    @SerializedName("7")
    private final String assignmentStartDate;
    @SerializedName("8")
    private final String assignmentExpiryDate;
    @SerializedName("9")
    private final int assignmentHasStudentOnlineSubmission;
    @SerializedName("a")
    private final String schoolDivName;
    @SerializedName("b")
    private final String schoolDivAbb;
    @SerializedName("c")
    private final int schoolDivHasImage;
    @SerializedName("d")
    private final String schoolDivImageLink;
    @SerializedName("e")
    private final int assignmentTotalNumberOfStudents;
    @SerializedName("f")
    private final int assignmentCheckNumberOfStudents;
    @SerializedName("g")
    private final int type;

    public AssignmentGiveModel(int assignmentId, int subjectHasImage, String subjectImageLink,
                               String subjectAbb, String subjectTitle, String assignmentTitle,
                               String assignmentStartDate, String assignmentExpiryDate,
                               int assignmentHasStudentOnlineSubmission, String schoolDivName,
                               String schoolDivAbb, int schoolDivHasImage, String schoolDivImageLink,
                               int assignmentTotalNumberOfStudents, int assignmentCheckNumberOfStudents,
                               int type) {
        this.assignmentId = assignmentId;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.subjectTitle = subjectTitle;
        this.assignmentTitle = assignmentTitle;
        this.assignmentStartDate = assignmentStartDate;
        this.assignmentExpiryDate = assignmentExpiryDate;
        this.assignmentHasStudentOnlineSubmission = assignmentHasStudentOnlineSubmission;
        this.schoolDivName = schoolDivName;
        this.schoolDivAbb = schoolDivAbb;
        this.schoolDivHasImage = schoolDivHasImage;
        this.schoolDivImageLink = schoolDivImageLink;
        this.assignmentTotalNumberOfStudents = assignmentTotalNumberOfStudents;
        this.assignmentCheckNumberOfStudents = assignmentCheckNumberOfStudents;
        this.type = type;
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

    public String getAssignmentStartDate() {
        return assignmentStartDate;
    }

    public String getAssignmentExpiryDate() {
        return assignmentExpiryDate;
    }

    public int getAssignmentHasStudentOnlineSubmission() {
        return assignmentHasStudentOnlineSubmission;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public String getSchoolDivAbb() {
        return schoolDivAbb;
    }

    public int getSchoolDivHasImage() {
        return schoolDivHasImage;
    }

    public String getSchoolDivImageLink() {
        return schoolDivImageLink;
    }

    public int getAssignmentTotalNumberOfStudents() {
        return assignmentTotalNumberOfStudents;
    }

    public int getAssignmentCheckNumberOfStudents() {
        return assignmentCheckNumberOfStudents;
    }

    public int getType() {
        return type;
    }
}
