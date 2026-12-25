package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualFeedbackChatModel {
    @SerializedName("1")
    private final int feedbackDoubtId;
    @SerializedName("2")
    private final int feedbackId;

    @SerializedName("3")
    private final String doubtTitle;
    @SerializedName("4")
    private final String doubtDescription;
    @SerializedName("5")
    private final int isClosed;
    @SerializedName("6")
    private final String feedbackDoubtRoom;
    @SerializedName("7")
    private final int sessionCreated;

    @SerializedName("8")
    private final String createdByUserName;
    @SerializedName("9")
    private final String createdByUserSubAccountType;
    @SerializedName("a")
    private final int createdByUserHasImage;
    @SerializedName("b")
    private final String createdByUserImageLink;
    @SerializedName("c")
    private final String createdByUserAbb;

    @SerializedName("d")
    private final String closedByUserName;
    @SerializedName("e")
    private final String closedByUserSubAccountType;
    @SerializedName("f")
    private final int closedByUserHasImage;
    @SerializedName("g")
    private final String closedByUserImageLink;
    @SerializedName("h")
    private final String closedByUserAbb;

    @SerializedName("i")
    private final String subjectTitle;
    @SerializedName("j")
    private final int subjectHasImage;
    @SerializedName("k")
    private final String subjectImageLink;
    @SerializedName("l")
    private final String subjectAbb;

    @SerializedName("m")
    private final String sessionTitle;
    @SerializedName("n")
    private final String sessionDescription;
    @SerializedName("o")
    private final String chapterTitle;
    @SerializedName("p")
    private final String chapterDescription;
    @SerializedName("q")
    private final String chapterPosition;

    @SerializedName("r")
    private final int pollSubmitted;
    @SerializedName("s")
    private final int vote;

    @SerializedName("t")
    private final String feedbackOppositeUserName;
    @SerializedName("u")
    private final String feedbackOppositeUserAbb;
    @SerializedName("v")
    private final int feedbackOppositeUserHasImage;
    @SerializedName("w")
    private final String feedbackOppositeUserImageLink;
    @SerializedName("x")
    private final String feedbackOppositeUserSubAccountType;
    @SerializedName("y")
    private final int feedbackOppositeUserOnline;
    @SerializedName("z")
    private final String feedbackOppositeUserLastSeen;

    @SerializedName("a1")
    private final String dateCreated;
    @SerializedName("a2")
    private final String dateModified;
    @SerializedName("a3")
    private final int isMute;
    @SerializedName("a4")
    private final String sessionNumber;

    public IndividualFeedbackChatModel(int feedbackDoubtId, int feedbackId, String doubtTitle,
                                       String doubtDescription, int isClosed, String feedbackDoubtRoom,
                                       int sessionCreated, String createdByUserName,
                                       String createdByUserSubAccountType, int createdByUserHasImage,
                                       String createdByUserImageLink, String createdByUserAbb,
                                       String closedByUserName, String closedByUserSubAccountType,
                                       int closedByUserHasImage, String closedByUserImageLink,
                                       String closedByUserAbb, String subjectTitle, int subjectHasImage,
                                       String subjectImageLink, String subjectAbb, String sessionTitle,
                                       String sessionDescription, String chapterTitle, String chapterDescription,
                                       String chapterPosition, int pollSubmitted, int vote,
                                       String feedbackOppositeUserName, String feedbackOppositeUserAbb,
                                       int feedbackOppositeUserHasImage, String feedbackOppositeUserImageLink,
                                       String feedbackOppositeUserSubAccountType, int feedbackOppositeUserOnline,
                                       String feedbackOppositeUserLastSeen, String dateCreated,
                                       String dateModified, int isMute, String sessionNumber) {
        this.feedbackDoubtId = feedbackDoubtId;
        this.feedbackId = feedbackId;
        this.doubtTitle = doubtTitle;
        this.doubtDescription = doubtDescription;
        this.isClosed = isClosed;
        this.feedbackDoubtRoom = feedbackDoubtRoom;
        this.sessionCreated = sessionCreated;
        this.createdByUserName = createdByUserName;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.closedByUserName = closedByUserName;
        this.closedByUserSubAccountType = closedByUserSubAccountType;
        this.closedByUserHasImage = closedByUserHasImage;
        this.closedByUserImageLink = closedByUserImageLink;
        this.closedByUserAbb = closedByUserAbb;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.chapterTitle = chapterTitle;
        this.chapterDescription = chapterDescription;
        this.chapterPosition = chapterPosition;
        this.pollSubmitted = pollSubmitted;
        this.vote = vote;
        this.feedbackOppositeUserName = feedbackOppositeUserName;
        this.feedbackOppositeUserAbb = feedbackOppositeUserAbb;
        this.feedbackOppositeUserHasImage = feedbackOppositeUserHasImage;
        this.feedbackOppositeUserImageLink = feedbackOppositeUserImageLink;
        this.feedbackOppositeUserSubAccountType = feedbackOppositeUserSubAccountType;
        this.feedbackOppositeUserOnline = feedbackOppositeUserOnline;
        this.feedbackOppositeUserLastSeen = feedbackOppositeUserLastSeen;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isMute = isMute;
        this.sessionNumber = sessionNumber;
    }

    public int getFeedbackDoubtId() {
        return feedbackDoubtId;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public String getDoubtTitle() {
        return doubtTitle;
    }

    public String getDoubtDescription() {
        return doubtDescription;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getFeedbackDoubtRoom() {
        return feedbackDoubtRoom;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public String getClosedByUserSubAccountType() {
        return closedByUserSubAccountType;
    }

    public int getClosedByUserHasImage() {
        return closedByUserHasImage;
    }

    public String getClosedByUserImageLink() {
        return closedByUserImageLink;
    }

    public String getClosedByUserAbb() {
        return closedByUserAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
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

    public String getChapterPosition() {
        return chapterPosition;
    }

    public int getPollSubmitted() {
        return pollSubmitted;
    }

    public int getVote() {
        return vote;
    }

    public String getFeedbackOppositeUserName() {
        return feedbackOppositeUserName;
    }

    public String getFeedbackOppositeUserAbb() {
        return feedbackOppositeUserAbb;
    }

    public int getFeedbackOppositeUserHasImage() {
        return feedbackOppositeUserHasImage;
    }

    public String getFeedbackOppositeUserImageLink() {
        return feedbackOppositeUserImageLink;
    }

    public String getFeedbackOppositeUserSubAccountType() {
        return feedbackOppositeUserSubAccountType;
    }

    public int getFeedbackOppositeUserOnline() {
        return feedbackOppositeUserOnline;
    }

    public String getFeedbackOppositeUserLastSeen() {
        return feedbackOppositeUserLastSeen;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsMute() {
        return isMute;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }
}
