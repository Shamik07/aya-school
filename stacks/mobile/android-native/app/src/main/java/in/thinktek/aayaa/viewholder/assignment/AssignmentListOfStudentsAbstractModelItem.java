package in.thinktek.aayaa.viewholder.assignment;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AssignmentListOfStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private int assignmentResultId;

    private String studentRollNumber;
    private String studentName;
    private String studentAbb;
    private int studentHasImage;
    private String studentImageLink;
    private String studentUserSubAccountType;

    private int grade;
    private String rank;
    private int completedByStudent;
    private int checkedByTeacher;

    private int teacherHasCommented;
    private String teacherComment;

    private int isPending;
    private int isResubmission;
    private String studentSubmissionLink;
    private int checkedForPlagiarism;
    private String plagiarismResultLink;

    private int plagiarismResult;
    private int attendanceToday;

    private int canEdit;
    private int assignmentHasOnlineSubmission;
    private int hasGrading;
    private int maxGrade;
    private int passingGrade;
    private int checkForPlagiarism;
    private int isExpired;
    private int isClosed;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private int assignmentId;
    private View coordinatorLayout;

    AssignmentListOfStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignmentListOfStudentsAbstractModelItem) {
            AssignmentListOfStudentsAbstractModelItem inItem = (AssignmentListOfStudentsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getAssignmentResultId() {
        return assignmentResultId;
    }

    public void setAssignmentResultId(int assignmentResultId) {
        this.assignmentResultId = assignmentResultId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public int getCompletedByStudent() {
        return completedByStudent;
    }

    public void setCompletedByStudent(int completedByStudent) {
        this.completedByStudent = completedByStudent;
    }

    public int getCheckedByTeacher() {
        return checkedByTeacher;
    }

    public void setCheckedByTeacher(int checkedByTeacher) {
        this.checkedByTeacher = checkedByTeacher;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public void setTeacherHasCommented(int teacherHasCommented) {
        this.teacherHasCommented = teacherHasCommented;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public int getIsPending() {
        return isPending;
    }

    public void setIsPending(int isPending) {
        this.isPending = isPending;
    }

    public int getIsResubmission() {
        return isResubmission;
    }

    public void setIsResubmission(int isResubmission) {
        this.isResubmission = isResubmission;
    }

    public String getStudentSubmissionLink() {
        return studentSubmissionLink;
    }

    public void setStudentSubmissionLink(String studentSubmissionLink) {
        this.studentSubmissionLink = studentSubmissionLink;
    }

    public int getCheckedForPlagiarism() {
        return checkedForPlagiarism;
    }

    public void setCheckedForPlagiarism(int checkedForPlagiarism) {
        this.checkedForPlagiarism = checkedForPlagiarism;
    }

    public String getPlagiarismResultLink() {
        return plagiarismResultLink;
    }

    public void setPlagiarismResultLink(String plagiarismResultLink) {
        this.plagiarismResultLink = plagiarismResultLink;
    }

    public int getPlagiarismResult() {
        return plagiarismResult;
    }

    public void setPlagiarismResult(int plagiarismResult) {
        this.plagiarismResult = plagiarismResult;
    }

    public int getAttendanceToday() {
        return attendanceToday;
    }

    public void setAttendanceToday(int attendanceToday) {
        this.attendanceToday = attendanceToday;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(int canEdit) {
        this.canEdit = canEdit;
    }

    public int getAssignmentHasOnlineSubmission() {
        return assignmentHasOnlineSubmission;
    }

    public void setAssignmentHasOnlineSubmission(int assignmentHasOnlineSubmission) {
        this.assignmentHasOnlineSubmission = assignmentHasOnlineSubmission;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public void setHasGrading(int hasGrading) {
        this.hasGrading = hasGrading;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public void setMaxGrade(int maxGrade) {
        this.maxGrade = maxGrade;
    }

    public int getPassingGrade() {
        return passingGrade;
    }

    public void setPassingGrade(int passingGrade) {
        this.passingGrade = passingGrade;
    }

    public int getCheckForPlagiarism() {
        return checkForPlagiarism;
    }

    public void setCheckForPlagiarism(int checkForPlagiarism) {
        this.checkForPlagiarism = checkForPlagiarism;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(int isExpired) {
        this.isExpired = isExpired;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}