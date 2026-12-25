package in.thinktek.aayaa.viewholder.examSection.student;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamsPracticeAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {


    private int examPracticeId;
    private String subjectTitle;
    private String subjectAbb;
    private int subjectHasImage;
    private String subjectImageLink;
    private String examStartDate;
    private String examFrom;
    private String examTo;
    private int daysLeftForExam;
    private String maxMarks;
    private String passingMarks;
    private String numberOfStudents;
    private String schoolTitle;
    private int questionPaperIsSet;
    private String createdByUserName;
    private String numberOfChapters;
    private int studentHasAlreadySignedUpForPracticeExam;
    private String duration;
    private int isExpired;
    private int isPrivate;
    private int isLive;
    private int chaptersAdded;
    private int differenceInMilliSeconds;
    private int showExtras;

    private String id;
    private int rootLayout;
    private String headerTitle;
    private int isCreator;

    ExamsPracticeAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamsPracticeAbstractModelItem) {
            ExamsPracticeAbstractModelItem inItem = (ExamsPracticeAbstractModelItem) inObject;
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

    public int getExamPracticeId() {
        return examPracticeId;
    }

    public void setExamPracticeId(int examPracticeId) {
        this.examPracticeId = examPracticeId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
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

    public String getExamStartDate() {
        return examStartDate;
    }

    public void setExamStartDate(String examStartDate) {
        this.examStartDate = examStartDate;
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

    public int getDaysLeftForExam() {
        return daysLeftForExam;
    }

    public void setDaysLeftForExam(int daysLeftForExam) {
        this.daysLeftForExam = daysLeftForExam;
    }

    public String getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(String maxMarks) {
        this.maxMarks = maxMarks;
    }

    public String getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(String passingMarks) {
        this.passingMarks = passingMarks;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(String numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public int getQuestionPaperIsSet() {
        return questionPaperIsSet;
    }

    public void setQuestionPaperIsSet(int questionPaperIsSet) {
        this.questionPaperIsSet = questionPaperIsSet;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public String getNumberOfChapters() {
        return numberOfChapters;
    }

    public void setNumberOfChapters(String numberOfChapters) {
        this.numberOfChapters = numberOfChapters;
    }

    public int getStudentHasAlreadySignedUpForPracticeExam() {
        return studentHasAlreadySignedUpForPracticeExam;
    }

    public void setStudentHasAlreadySignedUpForPracticeExam(int studentHasAlreadySignedUpForPracticeExam) {
        this.studentHasAlreadySignedUpForPracticeExam = studentHasAlreadySignedUpForPracticeExam;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(int isExpired) {
        this.isExpired = isExpired;
    }

    public int getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(int isPrivate) {
        this.isPrivate = isPrivate;
    }

    public int getIsLive() {
        return isLive;
    }

    public void setIsLive(int isLive) {
        this.isLive = isLive;
    }

    public int getChaptersAdded() {
        return chaptersAdded;
    }

    public void setChaptersAdded(int chaptersAdded) {
        this.chaptersAdded = chaptersAdded;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public void setDifferenceInMilliSeconds(int differenceInMilliSeconds) {
        this.differenceInMilliSeconds = differenceInMilliSeconds;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getShowExtras() {
        return showExtras;
    }

    public void setShowExtras(int showExtras) {
        this.showExtras = showExtras;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }
}