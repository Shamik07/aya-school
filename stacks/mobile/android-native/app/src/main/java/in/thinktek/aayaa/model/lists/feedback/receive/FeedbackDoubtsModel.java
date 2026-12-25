package in.thinktek.aayaa.model.lists.feedback.receive;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackDoubtsModel {
    @SerializedName("1")
    private final int feedbackDoubtChatId;
    @SerializedName("2")
    public int sessionCreated;
    @SerializedName("3")
    public String sessionNumber;
    @SerializedName("4")
    public String sessionTitle;
    @SerializedName("5")
    public String doubtTitle;
    @SerializedName("6")
    public String doubtRoom;
    @SerializedName("7")
    public String lastMessage;
    @SerializedName("8")
    public String createdByUserSubAccountType;
    @SerializedName("9")
    public int createdByUserHasPic;
    @SerializedName("a")
    public String createdByUserPic;
    @SerializedName("b")
    public String createdByUserName;
    @SerializedName("c")
    public String createdByUserAbb;
    @SerializedName("d")
    public String chapterTitle;
    @SerializedName("e")
    public String chapterPosition;
    @SerializedName("f")
    public String subjectTitle;
    @SerializedName("g")
    public String schoolDivName;
    @SerializedName("h")
    public String unreadMessageCount;
    @SerializedName("i")
    public int createdByUserIsOnline;
    @SerializedName("j")
    public String description;
    @SerializedName("k")
    public int isClosed;
    @SerializedName("l")
    public String closedByUserName;
    @SerializedName("m")
    public String dateCreated;
    @SerializedName("n")
    public int isToday;

    public FeedbackDoubtsModel(int feedbackDoubtChatId, int sessionCreated,
                               String sessionNumber, String sessionTitle,
                               String doubtTitle, String doubtRoom, String lastMessage,
                               String createdByUserSubAccountType, int createdByUserHasPic,
                               String createdByUserPic, String createdByUserName,
                               String createdByUserAbb, String chapterTitle, String chapterPosition,
                               String subjectTitle, String schoolDivName, String unreadMessageCount,
                               int createdByUserIsOnline, String description, int isClosed,
                               String closedByUserName, String dateCreated,int isToday) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
        this.sessionCreated = sessionCreated;
        this.sessionNumber = sessionNumber;
        this.sessionTitle = sessionTitle;
        this.doubtTitle = doubtTitle;
        this.doubtRoom = doubtRoom;
        this.lastMessage = lastMessage;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserHasPic = createdByUserHasPic;
        this.createdByUserPic = createdByUserPic;
        this.createdByUserName = createdByUserName;
        this.createdByUserAbb = createdByUserAbb;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.subjectTitle = subjectTitle;
        this.schoolDivName = schoolDivName;
        this.unreadMessageCount = unreadMessageCount;
        this.createdByUserIsOnline = createdByUserIsOnline;
        this.description = description;
        this.isClosed = isClosed;
        this.closedByUserName = closedByUserName;
        this.dateCreated = dateCreated;
        this.isToday = isToday;
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public String getDoubtTitle() {
        return doubtTitle;
    }

    public String getDoubtRoom() {
        return doubtRoom;
    }

    public String getLastMessage() {
        return lastMessage;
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

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public String getUnreadMessageCount() {
        return unreadMessageCount;
    }

    public int getCreatedByUserIsOnline() {
        return createdByUserIsOnline;
    }

    public String getDescription() {
        return description;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIsToday() {
        return isToday;
    }
}
