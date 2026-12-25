package in.thinktek.aayaa.viewholder.examSection.student;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamExamsStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int examId;
    private String examTitle;
    private String numberOfStudents;
    private int examState;
    private int isPartOfMainExam;
    private String mainExamName;
    private int subjectHasImage;
    private String subjectName;
    private String subjectImageLink;
    private String subjectAbb;
    private String examPassingMarks;
    private String examMaximumMarks;
    private String examFrom;
    private String examTo;
    private String examStartDate;
    private String numberOfDaysLeft;
    private int paperSet;
    private String createdBy;
    private String examDuration;
    private String examDescription;
    private int examStartTimeMilliseconds;
    private int examExamsStudentRootLayout;
    private String examExamsStudentHeaderType;
    private String examTimeTag;


    ExamExamsStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamExamsStudentAbstractModelItem) {
            ExamExamsStudentAbstractModelItem inItem = (ExamExamsStudentAbstractModelItem) inObject;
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

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(String numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public int getExamState() {
        return examState;
    }

    public void setExamState(int examState) {
        this.examState = examState;
    }

    public int getIsPartOfMainExam() {
        return isPartOfMainExam;
    }

    public void setIsPartOfMainExam(int isPartOfMainExam) {
        this.isPartOfMainExam = isPartOfMainExam;
    }

    public String getMainExamName() {
        return mainExamName;
    }

    public void setMainExamName(String mainExamName) {
        this.mainExamName = mainExamName;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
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

    public String getExamPassingMarks() {
        return examPassingMarks;
    }

    public void setExamPassingMarks(String examPassingMarks) {
        this.examPassingMarks = examPassingMarks;
    }

    public String getExamMaximumMarks() {
        return examMaximumMarks;
    }

    public void setExamMaximumMarks(String examMaximumMarks) {
        this.examMaximumMarks = examMaximumMarks;
    }

    public String getExamFrom() {
        return examFrom;
    }

    public void setExamFrom(String examFrom) {
        this.examFrom = examFrom;
    }

    public String getExamTo() {
        return examTo;
    }

    public void setExamTo(String examTo) {
        this.examTo = examTo;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public void setExamStartDate(String examStartDate) {
        this.examStartDate = examStartDate;
    }

    public String getNumberOfDaysLeft() {
        return numberOfDaysLeft;
    }

    public void setNumberOfDaysLeft(String numberOfDaysLeft) {
        this.numberOfDaysLeft = numberOfDaysLeft;
    }

    public int getPaperSet() {
        return paperSet;
    }

    public void setPaperSet(int paperSet) {
        this.paperSet = paperSet;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getExamDuration() {
        return examDuration;
    }

    public void setExamDuration(String examDuration) {
        this.examDuration = examDuration;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public void setExamDescription(String examDescription) {
        this.examDescription = examDescription;
    }

    public int getExamStartTimeMilliseconds() {
        return examStartTimeMilliseconds;
    }

    public void setExamStartTimeMilliseconds(int examStartTimeMilliseconds) {
        this.examStartTimeMilliseconds = examStartTimeMilliseconds;
    }

    public int getExamExamsStudentRootLayout() {
        return examExamsStudentRootLayout;
    }

    public void setExamExamsStudentRootLayout(int examExamsStudentRootLayout) {
        this.examExamsStudentRootLayout = examExamsStudentRootLayout;
    }

    public String getExamExamsStudentHeaderType() {
        return examExamsStudentHeaderType;
    }

    public void setExamExamsStudentHeaderType(String examExamsStudentHeaderType) {
        this.examExamsStudentHeaderType = examExamsStudentHeaderType;
    }

    public String getExamTimeTag() {
        return examTimeTag;
    }

    public void setExamTimeTag(String examTimeTag) {
        this.examTimeTag = examTimeTag;
    }
}