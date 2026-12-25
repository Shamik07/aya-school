package in.thinktek.aayaa.viewholder.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeedbackGiveDoubtsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int feedbackDoubtChatId;
    private int feedbackGiveDoubtsRootLayout;
    private String feedbackGiveDoubtsHeaderTitle;
    private String feedbackExpiryDate;

    private int sessionCreated;
    private int sessionNumber;
    private String sessionTitle;
    private String sessionDescription;

    private String feedbackDoubtRoom;
    private String feedbackDoubtTitle;

    private String feedbackDoubtDescription;
    private int feedbackDoubtIsClosed;
    private int unreadMessagesCount;

    private String feedbackDoubtLastMessage;

    private String feedbackDoubtClosedByUserName;

    private String chapterTitle;
    private String chapterDescription;
    private int chapterPosition;

    private String subjectTitle;
    private String subjectAbb;
    private int subjectHasImage;
    private String subjectImageLink;

    private String teacherName;
    private String teacherAbb;
    private String dateCreated;
    private int teacherHasImage;
    private String teacherImageLink;

    FeedbackGiveDoubtsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeedbackGiveDoubtsAbstractModelItem) {
            FeedbackGiveDoubtsAbstractModelItem inItem = (FeedbackGiveDoubtsAbstractModelItem) inObject;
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

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public void setFeedbackDoubtChatId(int feedbackDoubtChatId) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
    }

    int getFeedbackGiveDoubtsRootLayout() {
        return feedbackGiveDoubtsRootLayout;
    }

    String getFeedbackGiveDoubtsHeaderTitle() {
        return feedbackGiveDoubtsHeaderTitle;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public String getSessionDescription() {
        return sessionDescription;
    }

    public String getFeedbackDoubtRoom() {
        return feedbackDoubtRoom;
    }

    public String getFeedbackDoubtTitle() {
        return feedbackDoubtTitle;
    }

    public String getFeedbackDoubtDescription() {
        return feedbackDoubtDescription;
    }

    public int getFeedbackDoubtIsClosed() {
        return feedbackDoubtIsClosed;
    }

    public int getUnreadMessagesCount() {
        return unreadMessagesCount;
    }

    public String getFeedbackDoubtLastMessage() {
        return feedbackDoubtLastMessage;
    }

    public String getFeedbackDoubtClosedByUserName() {
        return feedbackDoubtClosedByUserName;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public int getChapterPosition() {
        return chapterPosition;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setFeedbackGiveDoubtsRootLayout(int feedbackGiveDoubtsRootLayout) {
        this.feedbackGiveDoubtsRootLayout = feedbackGiveDoubtsRootLayout;
    }

    public void setFeedbackGiveDoubtsHeaderTitle(String feedbackGiveDoubtsHeaderTitle) {
        this.feedbackGiveDoubtsHeaderTitle = feedbackGiveDoubtsHeaderTitle;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public void setSessionNumber(int sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public void setSessionDescription(String sessionDescription) {
        this.sessionDescription = sessionDescription;
    }

    public void setFeedbackDoubtRoom(String feedbackDoubtRoom) {
        this.feedbackDoubtRoom = feedbackDoubtRoom;
    }

    public void setFeedbackDoubtTitle(String feedbackDoubtTitle) {
        this.feedbackDoubtTitle = feedbackDoubtTitle;
    }

    public void setFeedbackDoubtDescription(String feedbackDoubtDescription) {
        this.feedbackDoubtDescription = feedbackDoubtDescription;
    }

    public void setFeedbackDoubtIsClosed(int feedbackDoubtIsClosed) {
        this.feedbackDoubtIsClosed = feedbackDoubtIsClosed;
    }

    public void setUnreadMessagesCount(int unreadMessagesCount) {
        this.unreadMessagesCount = unreadMessagesCount;
    }

    public void setFeedbackDoubtLastMessage(String feedbackDoubtLastMessage) {
        this.feedbackDoubtLastMessage = feedbackDoubtLastMessage;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public void setChapterPosition(int chapterPosition) {
        this.chapterPosition = chapterPosition;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public void setSubjectImageLink(String subjectImageLink) {
        this.subjectImageLink = subjectImageLink;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public void setFeedbackDoubtClosedByUserName(String feedbackDoubtClosedByUserName) {
        this.feedbackDoubtClosedByUserName = feedbackDoubtClosedByUserName;
    }

    public String getFeedbackExpiryDate() {
        return feedbackExpiryDate;
    }

    public void setFeedbackExpiryDate(String feedbackExpiryDate) {
        this.feedbackExpiryDate = feedbackExpiryDate;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }

    public void setChapterDescription(String chapterDescription) {
        this.chapterDescription = chapterDescription;
    }
}