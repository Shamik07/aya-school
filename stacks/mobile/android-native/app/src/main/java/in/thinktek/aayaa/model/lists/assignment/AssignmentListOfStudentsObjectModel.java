package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsObjectModel {
    @SerializedName("1")
    private final List<AssignmentListOfStudentsModel> listOfAssignmentListOfStudentsModel;
    @SerializedName("2")
    private final int isClosed;
    @SerializedName("3")
    private final int canEdit;
    @SerializedName("4")
    private final int assignmentHasOnlineSubmission;
    @SerializedName("5")
    private final int hasGrading;
    @SerializedName("6")
    private final int maxGrade;
    @SerializedName("7")
    private final int passingGrade;
    @SerializedName("8")
    private final int checkForPlagiarism;
    @SerializedName("9")
    private final int isExpired;

    public AssignmentListOfStudentsObjectModel(List<AssignmentListOfStudentsModel> listOfAssignmentListOfStudentsModel,
                                               int isClosed, int canEdit, int assignmentHasOnlineSubmission,
                                               int hasGrading, int maxGrade, int passingGrade,
                                               int checkForPlagiarism, int isExpired) {
        this.listOfAssignmentListOfStudentsModel = listOfAssignmentListOfStudentsModel;
        this.isClosed = isClosed;
        this.canEdit = canEdit;
        this.assignmentHasOnlineSubmission = assignmentHasOnlineSubmission;
        this.hasGrading = hasGrading;
        this.maxGrade = maxGrade;
        this.passingGrade = passingGrade;
        this.checkForPlagiarism = checkForPlagiarism;
        this.isExpired = isExpired;
    }

    public List<AssignmentListOfStudentsModel> getListOfAssignmentListOfStudentsModel() {
        return listOfAssignmentListOfStudentsModel;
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
