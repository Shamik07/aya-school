package in.thinktek.aayaa.viewholder.assignment;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AssignmentGiveAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;

    private int assignmentId;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private String subjectTitle;
    private String assignmentTitle;
    private String assignmentStartDate;
    private String assignmentExpiryDate;
    private int assignmentHasStudentOnlineSubmission;
    private String schoolDivName;
    private String schoolDivAbb;
    private int schoolDivHasImage;
    private String schoolDivImageLink;
    private int assignmentTotalNumberOfStudents;
    private int assignmentCheckNumberOfStudents;
    private int type;
    private String headerTitle;

    AssignmentGiveAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignmentGiveAbstractModelItem) {
            AssignmentGiveAbstractModelItem inItem = (AssignmentGiveAbstractModelItem) inObject;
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

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public void setSchoolDivName(String schoolDivName) {
        this.schoolDivName = schoolDivName;
    }

    public String getSchoolDivAbb() {
        return schoolDivAbb;
    }

    public void setSchoolDivAbb(String schoolDivAbb) {
        this.schoolDivAbb = schoolDivAbb;
    }

    public int getSchoolDivHasImage() {
        return schoolDivHasImage;
    }

    public void setSchoolDivHasImage(int schoolDivHasImage) {
        this.schoolDivHasImage = schoolDivHasImage;
    }

    public String getSchoolDivImageLink() {
        return schoolDivImageLink;
    }

    public void setSchoolDivImageLink(String schoolDivImageLink) {
        this.schoolDivImageLink = schoolDivImageLink;
    }

    public int getAssignmentTotalNumberOfStudents() {
        return assignmentTotalNumberOfStudents;
    }

    public void setAssignmentTotalNumberOfStudents(int assignmentTotalNumberOfStudents) {
        this.assignmentTotalNumberOfStudents = assignmentTotalNumberOfStudents;
    }

    public int getAssignmentCheckNumberOfStudents() {
        return assignmentCheckNumberOfStudents;
    }

    public void setAssignmentCheckNumberOfStudents(int assignmentCheckNumberOfStudents) {
        this.assignmentCheckNumberOfStudents = assignmentCheckNumberOfStudents;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }
}