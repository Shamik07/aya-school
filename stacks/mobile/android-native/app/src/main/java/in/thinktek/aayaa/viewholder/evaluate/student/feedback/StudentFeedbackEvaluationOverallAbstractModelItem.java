package in.thinktek.aayaa.viewholder.evaluate.student.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class StudentFeedbackEvaluationOverallAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int total;
    private int totalYes;
    private double divisionFeedbackResultAveragePercentage;
    private double studentFeedbackResultPercentage;
    private String subjectTitle;
    private String teacherName;
    private int teacherHasImage;
    private String teacherAbb;
    private String teacherImageLink;
    private int teacherId;
    private int teacherUserPrimeId;
    private String teacherUserSubAccountType;
    private int totalNumberOfStudentDoubtsAsked;
    private int totalNumberOfDivisionDoubtsAsked;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    StudentFeedbackEvaluationOverallAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof StudentFeedbackEvaluationOverallAbstractModelItem) {
            StudentFeedbackEvaluationOverallAbstractModelItem inItem = (StudentFeedbackEvaluationOverallAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalYes() {
        return totalYes;
    }

    public void setTotalYes(int totalYes) {
        this.totalYes = totalYes;
    }

    public double getDivisionFeedbackResultAveragePercentage() {
        return divisionFeedbackResultAveragePercentage;
    }

    public void setDivisionFeedbackResultAveragePercentage(double divisionFeedbackResultAveragePercentage) {
        this.divisionFeedbackResultAveragePercentage = divisionFeedbackResultAveragePercentage;
    }

    public double getStudentFeedbackResultPercentage() {
        return studentFeedbackResultPercentage;
    }

    public void setStudentFeedbackResultPercentage(double studentFeedbackResultPercentage) {
        this.studentFeedbackResultPercentage = studentFeedbackResultPercentage;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public int getTeacherUserPrimeId() {
        return teacherUserPrimeId;
    }

    public void setTeacherUserPrimeId(int teacherUserPrimeId) {
        this.teacherUserPrimeId = teacherUserPrimeId;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public void setTeacherUserSubAccountType(String teacherUserSubAccountType) {
        this.teacherUserSubAccountType = teacherUserSubAccountType;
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

    public int getTotalNumberOfStudentDoubtsAsked() {
        return totalNumberOfStudentDoubtsAsked;
    }

    public void setTotalNumberOfStudentDoubtsAsked(int totalNumberOfStudentDoubtsAsked) {
        this.totalNumberOfStudentDoubtsAsked = totalNumberOfStudentDoubtsAsked;
    }

    public int getTotalNumberOfDivisionDoubtsAsked() {
        return totalNumberOfDivisionDoubtsAsked;
    }

    public void setTotalNumberOfDivisionDoubtsAsked(int totalNumberOfDivisionDoubtsAsked) {
        this.totalNumberOfDivisionDoubtsAsked = totalNumberOfDivisionDoubtsAsked;
    }
}