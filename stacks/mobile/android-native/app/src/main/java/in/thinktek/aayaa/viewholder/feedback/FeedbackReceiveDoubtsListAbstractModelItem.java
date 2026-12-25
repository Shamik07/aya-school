package in.thinktek.aayaa.viewholder.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeedbackReceiveDoubtsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int feedbackDoubtChatId;
    private String title;
    private String description;
    private String room;
    private String lastMessage;
    private int isClosed;
    private String closedByUserName;
    private int isMute;
    private int unreadMessageCount;
    private int feedbackChatUserId;
    private String createdByUserPrimeId;
    private String createdByUserAccountId;
    private String createdByUserSubAccountType;
    private int createdByUserHasPic;
    private String createdByUserPic;
    private String createdByUserName;
    private String createdByUserAbb;
    private String createdByUserLastSeen;
    private int createdByUserOnline;
    private String dateCreated;
    private int evaluation;
    private int numberOfDoubts;
    private int numberOfActiveDoubts;
    private int feedbackIsExpired;
    private String feedbackExpiryDateTag;
    private int startTimeMilli;

    private String headerTitle;
    private int rootLayout;
    private int isPoll;

    FeedbackReceiveDoubtsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeedbackReceiveDoubtsListAbstractModelItem) {
            FeedbackReceiveDoubtsListAbstractModelItem inItem = (FeedbackReceiveDoubtsListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public void setFeedbackDoubtChatId(int feedbackDoubtChatId) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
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

    public int getIsMute() {
        return isMute;
    }

    public void setIsMute(int isMute) {
        this.isMute = isMute;
    }

    public int getUnreadMessageCount() {
        return unreadMessageCount;
    }

    public void setUnreadMessageCount(int unreadMessageCount) {
        this.unreadMessageCount = unreadMessageCount;
    }

    public int getFeedbackChatUserId() {
        return feedbackChatUserId;
    }

    public void setFeedbackChatUserId(int feedbackChatUserId) {
        this.feedbackChatUserId = feedbackChatUserId;
    }

    public String getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public void setCreatedByUserPrimeId(String createdByUserPrimeId) {
        this.createdByUserPrimeId = createdByUserPrimeId;
    }

    public String getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public void setCreatedByUserAccountId(String createdByUserAccountId) {
        this.createdByUserAccountId = createdByUserAccountId;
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

    public String getCreatedByUserLastSeen() {
        return createdByUserLastSeen;
    }

    public void setCreatedByUserLastSeen(String createdByUserLastSeen) {
        this.createdByUserLastSeen = createdByUserLastSeen;
    }

    public int getCreatedByUserOnline() {
        return createdByUserOnline;
    }

    public void setCreatedByUserOnline(int createdByUserOnline) {
        this.createdByUserOnline = createdByUserOnline;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(int evaluation) {
        this.evaluation = evaluation;
    }

    public int getNumberOfDoubts() {
        return numberOfDoubts;
    }

    public void setNumberOfDoubts(int numberOfDoubts) {
        this.numberOfDoubts = numberOfDoubts;
    }

    public int getNumberOfActiveDoubts() {
        return numberOfActiveDoubts;
    }

    public void setNumberOfActiveDoubts(int numberOfActiveDoubts) {
        this.numberOfActiveDoubts = numberOfActiveDoubts;
    }

    public int getFeedbackIsExpired() {
        return feedbackIsExpired;
    }

    public void setFeedbackIsExpired(int feedbackIsExpired) {
        this.feedbackIsExpired = feedbackIsExpired;
    }

    public String getFeedbackExpiryDateTag() {
        return feedbackExpiryDateTag;
    }

    public void setFeedbackExpiryDateTag(String feedbackExpiryDateTag) {
        this.feedbackExpiryDateTag = feedbackExpiryDateTag;
    }

    public int getStartTimeMilli() {
        return startTimeMilli;
    }

    public void setStartTimeMilli(int startTimeMilli) {
        this.startTimeMilli = startTimeMilli;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getIsPoll() {
        return isPoll;
    }

    public void setIsPoll(int isPoll) {
        this.isPoll = isPoll;
    }
}