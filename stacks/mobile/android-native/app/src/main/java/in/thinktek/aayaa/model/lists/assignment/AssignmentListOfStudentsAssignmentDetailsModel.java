package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsAssignmentDetailsModel {
    @SerializedName("0")
    private final int isClosed;
    @SerializedName("1")
    private final int canEdit;
    @SerializedName("2")
    private final int assignmentHasOnlineSubmission;
    @SerializedName("3")
    private final int hasGrading;
    @SerializedName("4")
    private final int maxGrade;
    @SerializedName("5")
    private final int passingGrade;
    @SerializedName("6")
    private final int checkForPlagiarism;
    @SerializedName("7")
    private final int isExpired;

    public AssignmentListOfStudentsAssignmentDetailsModel(int isClosed, int canEdit, int assignmentHasOnlineSubmission,
                                                          int hasGrading, int maxGrade, int passingGrade,
                                                          int checkForPlagiarism, int isExpired) {
        this.isClosed = isClosed;
        this.canEdit = canEdit;
        this.assignmentHasOnlineSubmission = assignmentHasOnlineSubmission;
        this.hasGrading = hasGrading;
        this.maxGrade = maxGrade;
        this.passingGrade = passingGrade;
        this.checkForPlagiarism = checkForPlagiarism;
        this.isExpired = isExpired;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public int getAssignmentHasOnlineSubmission() {
        return assignmentHasOnlineSubmission;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public int getPassingGrade() {
        return passingGrade;
    }

    public int getCheckForPlagiarism() {
        return checkForPlagiarism;
    }

    public int getIsExpired() {
        return isExpired;
    }
}
