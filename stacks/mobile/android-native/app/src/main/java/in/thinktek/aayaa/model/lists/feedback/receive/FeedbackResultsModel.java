package in.thinktek.aayaa.model.lists.feedback.receive;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackResultsModel {
    @SerializedName("1")
    private final int feedbackId;
    @SerializedName("2")
    public String feedbackEndTime;
    @SerializedName("3")
    public int sessionCreated;
    @SerializedName("4")
    public String sessionNumber;
    @SerializedName("5")
    public String sessionTitle;
    @SerializedName("6")
    public String sessionDescription;
    @SerializedName("7")
    public int isLive;
    @SerializedName("8")
    public int feedbackHasDoubts;
    @SerializedName("9")
    public String numberOfDoubts;
    @SerializedName("a")
    public int feedbackHasActiveDoubts;
    @SerializedName("b")
    public String numberOfActiveDoubts;
    @SerializedName("c")
    public String maxValidVotes;
    @SerializedName("d")
    public String validYes;
    @SerializedName("e")
    public String validNo;
    @SerializedName("f")
    public String chapterTitle;
    @SerializedName("g")
    public String chapterPosition;
    @SerializedName("h")
    public String subjectTitle;
    @SerializedName("i")
    public String subjectAbb;
    @SerializedName("j")
    public int subjectHasImage;
    @SerializedName("k")
    public String subjectImageLink;
    @SerializedName("l")
    public String schoolDivName;
    @SerializedName("m")
    public String schoolDivAbb;
    @SerializedName("n")
    public int schoolDivHasImage;
    @SerializedName("o")
    public String schoolDivImageLink;
    @SerializedName("p")
    public int feedbackType;

    public FeedbackResultsModel(int feedbackId, String feedbackEndTime,
                                int sessionCreated, String sessionNumber,
                                String sessionTitle, String sessionDescription,
                                int isLive, int feedbackHasDoubts, String numberOfDoubts,
                                int feedbackHasActiveDoubts, String numberOfActiveDoubts,
                                String maxValidVotes, String validYes, String validNo,
                                String chapterTitle, String chapterPosition, String subjectTitle,
                                String subjectAbb, int subjectHasImage, String subjectImageLink,
                                String schoolDivName, String schoolDivAbb, int schoolDivHasImage,
                                String schoolDivImageLink, int feedbackType) {
        this.feedbackId = feedbackId;
        this.feedbackEndTime = feedbackEndTime;
        this.sessionCreated = sessionCreated;
        this.sessionNumber = sessionNumber;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.isLive = isLive;
        this.feedbackHasDoubts = feedbackHasDoubts;
        this.numberOfDoubts = numberOfDoubts;
        this.feedbackHasActiveDoubts = feedbackHasActiveDoubts;
        this.numberOfActiveDoubts = numberOfActiveDoubts;
        this.maxValidVotes = maxValidVotes;
        this.validYes = validYes;
        this.validNo = validNo;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.schoolDivName = schoolDivName;
        this.schoolDivAbb = schoolDivAbb;
        this.schoolDivHasImage = schoolDivHasImage;
        this.schoolDivImageLink = schoolDivImageLink;
        this.feedbackType = feedbackType;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public String getFeedbackEndTime() {
        return feedbackEndTime;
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

    public String getSessionDescription() {
        return sessionDescription;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getFeedbackHasDoubts() {
        return feedbackHasDoubts;
    }

    public String getNumberOfDoubts() {
        return numberOfDoubts;
    }

    public int getFeedbackHasActiveDoubts() {
        return feedbackHasActiveDoubts;
    }

    public String getNumberOfActiveDoubts() {
        return numberOfActiveDoubts;
    }

    public String getMaxValidVotes() {
        return maxValidVotes;
    }

    public String getValidYes() {
        return validYes;
    }

    public String getValidNo() {
        return validNo;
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

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public String getSchoolDivAbb() {
        return schoolDivAbb;
    }

    public int getSchoolDivHasImage() {
        return schoolDivHasImage;
    }

    public String getSchoolDivImageLink() {
        return schoolDivImageLink;
    }

    public int getFeedbackType() {
        return feedbackType;
    }
}
