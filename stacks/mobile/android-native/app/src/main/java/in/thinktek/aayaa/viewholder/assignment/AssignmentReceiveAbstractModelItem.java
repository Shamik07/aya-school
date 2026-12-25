package in.thinktek.aayaa.viewholder.assignment;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AssignmentReceiveAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{


    private String id;
    private int rootLayout;
    private String receiveAssignmentsHeaderTitle;

    private int assignmentId;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private String subjectTitle;
    private String assignmentTitle;
    private String assignmentDescription;
    private String assignmentStartDate;
    private String assignmentExpiryDate;
    private int assignmentHasStudentOnlineSubmission;
    private int assignmentIsExpired;
    private int assignmentIsClosed;
    private int hasGrading;
    private String rank;
    private int grade;
    private int passingGrade;
    private int maxGrade;
    private String gradeMessage;
    private int completedByStudent;
    private int checkedByTeacher;
    private int teacherHasCommented;
    private String teacherComment;
    private int isPending;
    private int isResubmission;
    private String studentSubmissionLink;
    private String timeStamp;
    private int assignmentHeader;
    private String assignmentLink;
    private AssignmentReceiveModel assignmentReceiveModel;
    private int assignmentResultId;

    AssignmentReceiveAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignmentReceiveAbstractModelItem) {
            AssignmentReceiveAbstractModelItem inItem = (AssignmentReceiveAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    String getReceiveAssignmentsHeaderTitle() {
        return receiveAssignmentsHeaderTitle;
    }

    public void setReceiveAssignmentsHeaderTitle(String receiveAssignmentsHeaderTitle) {
        this.receiveAssignmentsHeaderTitle = receiveAssignmentsHeaderTitle;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public void setSubjectImageLink(String subjectImageLink) {
        this.subjectImageLink = subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    String getAssignmentDescription() {
        return assignmentDescription;
    }

    public void setAssignmentDescription(String assignmentDescription) {
        this.assignmentDescription = assignmentDescription;
    }

    public String getAssignmentStartDate() {
        return assignmentStartDate;
    }

    public void setAssignmentStartDate(String assignmentStartDate) {
        this.assignmentStartDate = assignmentStartDate;
    }

    public String getAssignmentExpiryDate() {
        return assignmentExpiryDate;
    }

    public void setAssignmentExpiryDate(String assignmentExpiryDate) {
        this.assignmentExpiryDate = assignmentExpiryDate;
    }

    public int getAssignmentHasStudentOnlineSubmission() {
        return assignmentHasStudentOnlineSubmission;
    }

    public void setAssignmentHasStudentOnlineSubmission(int assignmentHasStudentOnlineSubmission) {
        this.assignmentHasStudentOnlineSubmission = assignmentHasStudentOnlineSubmission;
    }

    public int getAssignmentIsExpired() {
        return assignmentIsExpired;
    }

    public void setAssignmentIsExpired(int assignmentIsExpired) {
        this.assignmentIsExpired = assignmentIsExpired;
    }

    public int getAssignmentIsClosed() {
        return assignmentIsClosed;
    }

    public void setAssignmentIsClosed(int assignmentIsClosed) {
        this.assignmentIsClosed = assignmentIsClosed;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public void setHasGrading(int hasGrading) {
        this.hasGrading = hasGrading;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public int getPassingGrade() {
        return passingGrade;
    }

    public void setPassingGrade(int passingGrade) {
        this.passingGrade = passingGrade;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public void setMaxGrade(int maxGrade) {
        this.maxGrade = maxGrade;
    }

    public String getGradeMessage() {
        return gradeMessage;
    }

    public void setGradeMessage(String gradeMessage) {
        this.gradeMessage = gradeMessage;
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

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public int getAssignmentHeader() {
        return assignmentHeader;
    }

    public void setAssignmentHeader(int assignmentHeader) {
        this.assignmentHeader = assignmentHeader;
    }

    public String getAssignmentLink() {
        return assignmentLink;
    }

    public void setAssignmentLink(String assignmentLink) {
        this.assignmentLink = assignmentLink;
    }

    public AssignmentReceiveModel getAssignmentReceiveModel() {
        return assignmentReceiveModel;
    }

    public void setAssignmentReceiveModel(AssignmentReceiveModel assignmentReceiveModel) {
        this.assignmentReceiveModel = assignmentReceiveModel;
    }

    public int getAssignmentResultId() {
        return assignmentResultId;
    }

    public void setAssignmentResultId(int assignmentResultId) {
        this.assignmentResultId = assignmentResultId;
    }
}