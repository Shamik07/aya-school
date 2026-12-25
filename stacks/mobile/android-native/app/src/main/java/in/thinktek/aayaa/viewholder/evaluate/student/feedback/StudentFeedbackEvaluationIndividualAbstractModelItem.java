package in.thinktek.aayaa.viewholder.evaluate.student.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class StudentFeedbackEvaluationIndividualAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private String headerTitle;

    private int isExpired;
    private String feedbackEndTime;
    private int feedbackPollSubmitted;
    private int voteCharacOutcome;
    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private String teacherName;
    private int teacherHasImage;
    private String teacherAbb;
    private String teacherImageLink;
    private int teacherId;
    private int teacherUserPrimeId;
    private String teacherUserSubAccountType;
    private String sessionNumber;
    private int sessionCreated;
    private String chapterTitle;
    private String chapterPosition;
    private String sessionTitle;
    private int feedbackResult;
    private int sessionId;

    StudentFeedbackEvaluationIndividualAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof StudentFeedbackEvaluationIndividualAbstractModelItem) {
            StudentFeedbackEvaluationIndividualAbstractModelItem inItem = (StudentFeedbackEvaluationIndividualAbstractModelItem) inObject;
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

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(int isExpired) {
        this.isExpired = isExpired;
    }

    public String getFeedbackEndTime() {
        return feedbackEndTime;
    }

    public void setFeedbackEndTime(String feedbackEndTime) {
        this.feedbackEndTime = feedbackEndTime;
    }

    public int getFeedbackPollSubmitted() {
        return feedbackPollSubmitted;
    }

    public void setFeedbackPollSubmitted(int feedbackPollSubmitted) {
        this.feedbackPollSubmitted = feedbackPollSubmitted;
    }

    public int getVoteCharacOutcome() {
        return voteCharacOutcome;
    }

    public void setVoteCharacOutcome(int voteCharacOutcome) {
        this.voteCharacOutcome = voteCharacOutcome;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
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

    public String getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(String sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public void setChapterPosition(String chapterPosition) {
        this.chapterPosition = chapterPosition;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public int getFeedbackResult() {
        return feedbackResult;
    }

    public void setFeedbackResult(int feedbackResult) {
        this.feedbackResult = feedbackResult;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

}