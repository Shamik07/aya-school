package in.thinktek.aayaa.model.lists.feedback.give;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackGiveDoubtsModel {
    @SerializedName("1")
    private final int feedbackDoubtChatId;
    @SerializedName("2")
    private final String feedbackExpiryDate;
    @SerializedName("3")
    private final int sessionCreated;
    @SerializedName("4")
    private final int sessionNumber;
    @SerializedName("5")
    private final String sessionTitle;
    @SerializedName("6")
    private final String sessionDescription;

    @SerializedName("7")
    private final String feedbackDoubtRoom;
    @SerializedName("8")
    private final String feedbackDoubtTitle;
    @SerializedName("9")
    private final String feedbackDoubtDescription;
    @SerializedName("a")
    private final int feedbackDoubtIsClosed;
    @SerializedName("b")
    private final int unreadMessagesCount;

    @SerializedName("c")
    private final String feedbackDoubtLastMessage;

    @SerializedName("d")
    private final String feedbackDoubtClosedByUserName;

    @SerializedName("e")
    private final String chapterTitle;
    @SerializedName("f")
    private final int chapterPosition;

    @SerializedName("g")
    private final String subjectTitle;
    @SerializedName("h")
    private final String subjectAbb;
    @SerializedName("i")
    private final int subjectHasImage;
    @SerializedName("j")
    private final String subjectImageLink;

    @SerializedName("k")
    private final String teacherName;
    @SerializedName("l")
    private final String teacherAbb;
    @SerializedName("m")
    private final int teacherHasImage;
    @SerializedName("n")
    private final String teacherImageLink;
    @SerializedName("o")
    private final String dateCreated;

    @SerializedName("p")
    private final String chapterDescription;

    public FeedbackGiveDoubtsModel(int feedbackDoubtChatId, String feedbackExpiryDate,
                                   int sessionCreated, int sessionNumber, String sessionTitle,
                                   String sessionDescription, String feedbackDoubtRoom,
                                   String feedbackDoubtTitle, String feedbackDoubtDescription,
                                   int feedbackDoubtIsClosed, int unreadMessagesCount,
                                   String feedbackDoubtLastMessage, String feedbackDoubtClosedByUserName,
                                   String chapterTitle, int chapterPosition,
                                   String subjectTitle, String subjectAbb, int subjectHasImage,
                                   String subjectImageLink, String teacherName, String teacherAbb,
                                   int teacherHasImage, String teacherImageLink, String dateCreated,
                                   String chapterDescription) {
        this.feedbackDoubtChatId = feedbackDoubtChatId;
        this.feedbackExpiryDate = feedbackExpiryDate;
        this.sessionCreated = sessionCreated;
        this.sessionNumber = sessionNumber;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.feedbackDoubtRoom = feedbackDoubtRoom;
        this.feedbackDoubtTitle = feedbackDoubtTitle;
        this.feedbackDoubtDescription = feedbackDoubtDescription;
        this.feedbackDoubtIsClosed = feedbackDoubtIsClosed;
        this.unreadMessagesCount = unreadMessagesCount;
        this.feedbackDoubtLastMessage = feedbackDoubtLastMessage;
        this.feedbackDoubtClosedByUserName = feedbackDoubtClosedByUserName;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.dateCreated = dateCreated;
        this.chapterDescription = chapterDescription;
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
    }

    public String getFeedbackExpiryDate() {
        return feedbackExpiryDate;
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

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }
}
