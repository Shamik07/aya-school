package in.thinktek.aayaa.viewholder.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeedbackReceiveDoubtsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int feedbackDoubtChatId;
    private int feedbackReceiveDoubtsRootLayout;
    private String feedbackReceiveDoubtsHeaderTitle;
    public int sessionCreated;
    public String sessionNumber;
    public String sessionTitle;
    public String doubtTitle;
    public String doubtRoom;
    public String lastMessage;
    public String createdByUserSubAccountType;
    public int createdByUserHasPic;
    public String createdByUserPic;
    public String createdByUserName;
    public String createdByUserAbb;
    public String chapterTitle;
    public String chapterPosition;
    public String subjectTitle;
    public String schoolDivName;
    public String unreadMessageCount;
    public int createdByUserIsOnline;
    public String description;
    public int isClosed;
    public String closedByUserName;
    public String dateCreated;

    FeedbackReceiveDoubtsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeedbackReceiveDoubtsAbstractModelItem) {
            FeedbackReceiveDoubtsAbstractModelItem inItem = (FeedbackReceiveDoubtsAbstractModelItem) inObject;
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

    public int getFeedbackReceiveDoubtsRootLayout() {
        return feedbackReceiveDoubtsRootLayout;
    }

    public void setFeedbackReceiveDoubtsRootLayout(int feedbackReceiveDoubtsRootLayout) {
        this.feedbackReceiveDoubtsRootLayout = feedbackReceiveDoubtsRootLayout;
    }

    public String getFeedbackReceiveDoubtsHeaderTitle() {
        return feedbackReceiveDoubtsHeaderTitle;
    }

    public void setFeedbackReceiveDoubtsHeaderTitle(String feedbackReceiveDoubtsHeaderTitle) {
        this.feedbackReceiveDoubtsHeaderTitle = feedbackReceiveDoubtsHeaderTitle;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(String sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public String getDoubtTitle() {
        return doubtTitle;
    }

    public void setDoubtTitle(String doubtTitle) {
        this.doubtTitle = doubtTitle;
    }

    public String getDoubtRoom() {
        return doubtRoom;
    }

    public void setDoubtRoom(String doubtRoom) {
        this.doubtRoom = doubtRoom;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public int getCreatedByUserHasPic() {
        return createdByUserHasPic;
    }

    public void setCreatedByUserHasPic(int createdByUserHasPic) {
        this.createdByUserHasPic = createdByUserHasPic;
    }

    public String getCreatedByUserPic() {
        return createdByUserPic;
    }

    public void setCreatedByUserPic(String createdByUserPic) {
        this.createdByUserPic = createdByUserPic;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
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

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public void setSchoolDivName(String schoolDivName) {
        this.schoolDivName = schoolDivName;
    }

    public String getUnreadMessageCount() {
        return unreadMessageCount;
    }

    public void setUnreadMessageCount(String unreadMessageCount) {
        this.unreadMessageCount = unreadMessageCount;
    }

    public int getCreatedByUserIsOnline() {
        return createdByUserIsOnline;
    }

    public void setCreatedByUserIsOnline(int createdByUserIsOnline) {
        this.createdByUserIsOnline = createdByUserIsOnline;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public void setClosedByUserName(String closedByUserName) {
        this.closedByUserName = closedByUserName;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}