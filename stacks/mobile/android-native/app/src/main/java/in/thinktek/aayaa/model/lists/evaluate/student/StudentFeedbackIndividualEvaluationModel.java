package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class StudentFeedbackIndividualEvaluationModel {
    @SerializedName("1")
    private final int isExpired;
    @SerializedName("2")
    private final String feedbackEndTime;
    @SerializedName("3")
    private final int feedbackPollSubmitted;
    @SerializedName("4")
    private final int voteCharacOutcome;
    @SerializedName("5")
    private final String subjectTitle;
    @SerializedName("6")
    private final int subjectHasImage;
    @SerializedName("7")
    private final String subjectImageLink;
    @SerializedName("8")
    private final String subjectAbb;
    @SerializedName("9")
    private final String teacherName;
    @SerializedName("a")
    private final int teacherHasImage;
    @SerializedName("b")
    private final String teacherAbb;
    @SerializedName("c")
    private final String teacherImageLink;
    @SerializedName("d")
    private final int teacherId;
    @SerializedName("e")
    private final int teacherUserPrimeId;
    @SerializedName("f")
    private final String teacherUserSubAccountType;
    @SerializedName("g")
    private final String sessionNumber;
    @SerializedName("h")
    private final int sessionCreated;
    @SerializedName("i")
    private final String chapterTitle;
    @SerializedName("j")
    private final String chapterPosition;
    @SerializedName("k")
    private final String sessionTitle;
    @SerializedName("l")
    private final int feedbackResult;
    @SerializedName("m")
    private final int sessionId;

    public StudentFeedbackIndividualEvaluationModel(int isExpired, String feedbackEndTime, int feedbackPollSubmitted,
                                                    int voteCharacOutcome, String subjectTitle, int subjectHasImage,
                                                    String subjectImageLink, String subjectAbb, String teacherName,
                                                    int teacherHasImage, String teacherAbb, String teacherImageLink,
                                                    int teacherId, int teacherUserPrimeId, String teacherUserSubAccountType,
                                                    String sessionNumber, int sessionCreated, String chapterTitle,
                                                    String chapterPosition, String sessionTitle,
                                                    int feedbackResult, int sessionId) {
        this.isExpired = isExpired;
        this.feedbackEndTime = feedbackEndTime;
        this.feedbackPollSubmitted = feedbackPollSubmitted;
        this.voteCharacOutcome = voteCharacOutcome;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherAbb = teacherAbb;
        this.teacherImageLink = teacherImageLink;
        this.teacherId = teacherId;
        this.teacherUserPrimeId = teacherUserPrimeId;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.sessionNumber = sessionNumber;
        this.sessionCreated = sessionCreated;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.sessionTitle = sessionTitle;
        this.feedbackResult = feedbackResult;
        this.sessionId = sessionId;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public String getFeedbackEndTime() {
        return feedbackEndTime;
    }

    public int getFeedbackPollSubmitted() {
        return feedbackPollSubmitted;
    }

    public int getVoteCharacOutcome() {
        return voteCharacOutcome;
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

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public int getTeacherUserPrimeId() {
        return teacherUserPrimeId;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public int getFeedbackResult() {
        return feedbackResult;
    }

    public int getSessionId() {
        return sessionId;
    }
}