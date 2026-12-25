package in.thinktek.aayaa.model.lists.feedback.give;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackGiveTodayPendingModel {
    @SerializedName("1")
    private final int feedbackId;
    @SerializedName("2")
    private final String feedbackExpiringIn;
    @SerializedName("3")
    private final int sessionCreated;
    @SerializedName("4")
    private final int sessionNumber;
    @SerializedName("5")
    private final String sessionTitle;
    @SerializedName("6")
    private final String sessionDescription;

    @SerializedName("7")
    private final String chapterTitle;
    @SerializedName("8")
    private final String chapterDescription;
    @SerializedName("9")
    private final int chapterPosition;

    @SerializedName("a")
    private final int feedbackPollSubmitted;
    @SerializedName("b")
    private final int feedbackPollVote;
    @SerializedName("c")
    private final int feedbackDoubtSubmitted;
    @SerializedName("d")
    private final int feedbackDoubtChatId;
    @SerializedName("e")
    private final String feedbackDoubtRoom;
    @SerializedName("f")
    private final String feedbackDoubtTitle;
    @SerializedName("g")
    private final String feedbackDoubtDescription;
    @SerializedName("h")
    private final int feedbackDoubtIsClosed;
    @SerializedName("i")
    private final int unreadMessagesCount;

    @SerializedName("j")
    private final String subjectTitle;
    @SerializedName("k")
    private final String subjectAbb;
    @SerializedName("l")
    private final int subjectHasImage;
    @SerializedName("m")
    private final String subjectImageLink;

    @SerializedName("n")
    private final String teacherName;
    @SerializedName("o")
    private final String teacherAbb;
    @SerializedName("p")
    private final String teacherUserSubAccountType;
    @SerializedName("q")
    private final int teacherHasImage;
    @SerializedName("r")
    private final String teacherImageLink;

    public FeedbackGiveTodayPendingModel(int feedbackId, String feedbackExpiringIn,
                                         int sessionCreated, int sessionNumber,
                                         String sessionTitle, String sessionDescription,
                                         String chapterTitle, String chapterDescription,
                                         int chapterPosition, int feedbackPollSubmitted,
                                         int feedbackPollVote, int feedbackDoubtSubmitted,
                                         int feedbackDoubtChatId, String feedbackDoubtRoom,
                                         String feedbackDoubtTitle, String feedbackDoubtDescription,
                                         int feedbackDoubtIsClosed, int unreadMessagesCount, String subjectTitle,
                                         String subjectAbb, int subjectHasImage, String subjectImageLink,
                                         String teacherName, String teacherAbb, String teacherUserSubAccountType,
                                         int teacherHasImage, String teacherImageLink) {
        this.feedbackId = feedbackId;
        this.feedbackExpiringIn = feedbackExpiringIn;
        this.sessionCreated = sessionCreated;
        this.sessionNumber = sessionNumber;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.chapterTitle = chapterTitle;
        this.chapterDescription = chapterDescription;
        this.chapterPosition = chapterPosition;
        this.feedbackPollSubmitted = feedbackPollSubmitted;
        this.feedbackPollVote = feedbackPollVote;
        this.feedbackDoubtSubmitted = feedbackDoubtSubmitted;
        this.feedbackDoubtChatId = feedbackDoubtChatId;
        this.feedbackDoubtRoom = feedbackDoubtRoom;
        this.feedbackDoubtTitle = feedbackDoubtTitle;
        this.feedbackDoubtDescription = feedbackDoubtDescription;
        this.feedbackDoubtIsClosed = feedbackDoubtIsClosed;
        this.unreadMessagesCount = unreadMessagesCount;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public String getFeedbackExpiringIn() {
        return feedbackExpiringIn;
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

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }

    public int getChapterPosition() {
        return chapterPosition;
    }

    public int getFeedbackPollSubmitted() {
        return feedbackPollSubmitted;
    }

    public int getFeedbackPollVote() {
        return feedbackPollVote;
    }

    public int getFeedbackDoubtSubmitted() {
        return feedbackDoubtSubmitted;
    }

    public int getFeedbackDoubtChatId() {
        return feedbackDoubtChatId;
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

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }
}
