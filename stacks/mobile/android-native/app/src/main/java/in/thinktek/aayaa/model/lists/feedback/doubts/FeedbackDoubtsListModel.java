package in.thinktek.aayaa.model.lists.feedback.doubts;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackDoubtsListModel {
    @SerializedName("1")
    private final int feedbackDoubtChatId;
    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final String description;
    @SerializedName("4")
    private final String room;
    @SerializedName("5")
    private final String lastMessage;
    @SerializedName("6")
    private final int isClosed;
    @SerializedName("7")
    private final String closedByUserName;
    @SerializedName("8")
    private final int isMute;
    @SerializedName("9")
    private final int unreadMessageCount;
    @SerializedName("a")
    private final int feedbackChatUserId;
    @SerializedName("b")
    private final String createdByUserPrimeId;
    @SerializedName("c")
    private final String createdByUserAccountId;
    @SerializedName("d")
    private final String createdByUserSubAccountType;
    @SerializedName("e")
    private final int createdByUserHasPic;
    @SerializedName("f")
    private final String createdByUserPic;
    @SerializedName("g")
    private final String createdByUserName;
    @SerializedName("h")
    private final String createdByUserAbb;
    @SerializedName("i")
    private final String createdByUserLastSeen;
    @SerializedName("j")
    private final int createdByUserOnline;
    @SerializedName("k")
    private final String dateCreated;

    public FeedbackDoubtsListModel(int feedbackDoubtChatId, String title, String description,
                                   String room, String lastMessage, int isClosed,
                                   String closedByUserName, int isMute, int unreadMessageCount,
                                   int feedbackChatUserId, String createdByUserPrimeId,
                                   String createdByUserAccountId, String createdByUserSubAccountType,
                                   int createdByUserHasPic, String createdByUserPic,
                                   String createdByUserName, String createdByUserAbb,
                                   String createdByUserLastSeen, int createdByUserOnline,
                                   String dateCreated) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
        this.title = title;
        this.description = description;
        this.room = room;
        this.lastMessage = lastMessage;
        this.isClosed = isClosed;
        this.closedByUserName = closedByUserName;
        this.isMute = isMute;
        this.unreadMessageCount = unreadMessageCount;
        this.feedbackChatUserId = feedbackChatUserId;
        this.createdByUserPrimeId = createdByUserPrimeId;
        this.createdByUserAccountId = createdByUserAccountId;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserHasPic = createdByUserHasPic;
        this.createdByUserPic = createdByUserPic;
        this.createdByUserName = createdByUserName;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserLastSeen = createdByUserLastSeen;
        this.createdByUserOnline = createdByUserOnline;
        this.dateCreated = dateCreated;
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRoom() {
        return room;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public int getIsMute() {
        return isMute;
    }

    public int getUnreadMessageCount() {
        return unreadMessageCount;
    }

    public int getFeedbackChatUserId() {
        return feedbackChatUserId;
    }

    public String getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public String getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public int getCreatedByUserHasPic() {
        return createdByUserHasPic;
    }

    public String getCreatedByUserPic() {
        return createdByUserPic;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserLastSeen() {
        return createdByUserLastSeen;
    }

    public int getCreatedByUserOnline() {
        return createdByUserOnline;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
