package in.thinktek.aayaa.viewholder.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeedbackGiveAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private int feedbackId;
    private String feedbackTitle;
    private int sessionCreated;
    private int sessionNumber;
    public String sessionTitle;
    public String sessionDescription;
    public String chapterTitle;
    public String chapterDescription;
    public int chapterPosition;
    public int feedbackPollSubmitted;
    public int feedbackPollVote;
    public int feedbackDoubtSubmitted;
    public int feedbackDoubtChatId;
    public String feedbackDoubtRoom;
    public String feedbackDoubtTitle;
    public String feedbackDoubtDescription;
    public int feedbackDoubtIsClosed;
    public int unreadMessagesCount;
    public String subjectTitle;
    public String subjectAbb;
    public int subjectHasImage;
    public String subjectImageLink;
    public String teacherName;
    public String teacherAbb;
    public String teacherUserSubAccountType;
    public int teacherHasImage;
    public String teacherImageLink;

    public int feedbackIsExpired;
    public String feedbackExpiryDate;

    private String feedbackHeaderTitle;

    FeedbackGiveAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeedbackGiveAbstractModelItem) {
            FeedbackGiveAbstractModelItem inItem = (FeedbackGiveAbstractModelItem) inObject;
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

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getFeedbackTitle() {
        return feedbackTitle;
    }

    public void setFeedbackTitle(String feedbackTitle) {
        this.feedbackTitle = feedbackTitle;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(int sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public String getSessionDescription() {
        return sessionDescription;
    }

    public void setSessionDescription(String sessionDescription) {
        this.sessionDescription = sessionDescription;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }

    public void setChapterDescription(String chapterDescription) {
        this.chapterDescription = chapterDescription;
    }

    public int getChapterPosition() {
        return chapterPosition;
    }

    public void setChapterPosition(int chapterPosition) {
        this.chapterPosition = chapterPosition;
    }

    public int getFeedbackPollSubmitted() {
        return feedbackPollSubmitted;
    }

    public void setFeedbackPollSubmitted(int feedbackPollSubmitted) {
        this.feedbackPollSubmitted = feedbackPollSubmitted;
    }

    public int getFeedbackPollVote() {
        return feedbackPollVote;
    }

    public void setFeedbackPollVote(int feedbackPollVote) {
        this.feedbackPollVote = feedbackPollVote;
    }

    public int getFeedbackDoubtSubmitted() {
        return feedbackDoubtSubmitted;
    }

    public void setFeedbackDoubtSubmitted(int feedbackDoubtSubmitted) {
        this.feedbackDoubtSubmitted = feedbackDoubtSubmitted;
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public void setFeedbackDoubtChatId(int feedbackDoubtChatId) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
    }

    public String getFeedbackDoubtRoom() {
        return feedbackDoubtRoom;
    }

    public void setFeedbackDoubtRoom(String feedbackDoubtRoom) {
        this.feedbackDoubtRoom = feedbackDoubtRoom;
    }

    public String getFeedbackDoubtTitle() {
        return feedbackDoubtTitle;
    }

    public void setFeedbackDoubtTitle(String feedbackDoubtTitle) {
        this.feedbackDoubtTitle = feedbackDoubtTitle;
    }

    public String getFeedbackDoubtDescription() {
        return feedbackDoubtDescription;
    }

    public void setFeedbackDoubtDescription(String feedbackDoubtDescription) {
        this.feedbackDoubtDescription = feedbackDoubtDescription;
    }

    public int getFeedbackDoubtIsClosed() {
        return feedbackDoubtIsClosed;
    }

    public void setFeedbackDoubtIsClosed(int feedbackDoubtIsClosed) {
        this.feedbackDoubtIsClosed = feedbackDoubtIsClosed;
    }

    public int getUnreadMessagesCount() {
        return unreadMessagesCount;
    }

    public void setUnreadMessagesCount(int unreadMessagesCount) {
        this.unreadMessagesCount = unreadMessagesCount;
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

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public void setTeacherUserSubAccountType(String teacherUserSubAccountType) {
        this.teacherUserSubAccountType = teacherUserSubAccountType;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public int getFeedbackIsExpired() {
        return feedbackIsExpired;
    }

    public void setFeedbackIsExpired(int feedbackIsExpired) {
        this.feedbackIsExpired = feedbackIsExpired;
    }

    public String getFeedbackExpiryDate() {
        return feedbackExpiryDate;
    }

    public void setFeedbackExpiryDate(String feedbackExpiryDate) {
        this.feedbackExpiryDate = feedbackExpiryDate;
    }

    public String getFeedbackHeaderTitle() {
        return feedbackHeaderTitle;
    }

    public void setFeedbackHeaderTitle(String feedbackHeaderTitle) {
        this.feedbackHeaderTitle = feedbackHeaderTitle;
    }
}