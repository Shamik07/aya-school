package in.thinktek.aayaa.viewholder.feedback;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeedbackReceiveResultsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int feedbackId;
    private int feedbackReceiveRootLayout;
    private String feedbackReceiveHeaderTitle;
    public String feedbackEndTime;
    public int sessionCreated;
    public String sessionNumber;
    public String sessionTitle;
    public String sessionDescription;
    public int isLive;
    public int feedbackHasDoubts;
    public String numberOfDoubts;
    public int feedbackHasActiveDoubts;
    public String numberOfActiveDoubts;
    public String maxValidVotes;
    public String validYes;
    public String validNo;
    public String chapterTitle;
    public String chapterPosition;
    public String subjectTitle;
    public String subjectAbb;
    public int subjectHasImage;
    public String subjectImageLink;
    public String schoolDivName;
    public String schoolDivAbb;
    public int schoolDivHasImage;
    public String schoolDivImageLink;
    public int feedbackType;

    FeedbackReceiveResultsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeedbackReceiveResultsAbstractModelItem) {
            FeedbackReceiveResultsAbstractModelItem inItem = (FeedbackReceiveResultsAbstractModelItem) inObject;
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

    int getFeedbackReceiveRootLayout() {
        return feedbackReceiveRootLayout;
    }

    public void setFeedbackReceiveRootLayout(int feedbackReceiveRootLayout) {
        this.feedbackReceiveRootLayout = feedbackReceiveRootLayout;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    String getFeedbackReceiveHeaderTitle() {
        return feedbackReceiveHeaderTitle;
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

    public void setFeedbackReceiveHeaderTitle(String feedbackReceiveHeaderTitle) {
        this.feedbackReceiveHeaderTitle = feedbackReceiveHeaderTitle;
    }

    public void setFeedbackEndTime(String feedbackEndTime) {
        this.feedbackEndTime = feedbackEndTime;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public void setSessionNumber(String sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public void setSessionDescription(String sessionDescription) {
        this.sessionDescription = sessionDescription;
    }

    public void setIsLive(int isLive) {
        this.isLive = isLive;
    }

    public void setFeedbackHasDoubts(int feedbackHasDoubts) {
        this.feedbackHasDoubts = feedbackHasDoubts;
    }

    public void setNumberOfDoubts(String numberOfDoubts) {
        this.numberOfDoubts = numberOfDoubts;
    }

    public void setFeedbackHasActiveDoubts(int feedbackHasActiveDoubts) {
        this.feedbackHasActiveDoubts = feedbackHasActiveDoubts;
    }

    public void setNumberOfActiveDoubts(String numberOfActiveDoubts) {
        this.numberOfActiveDoubts = numberOfActiveDoubts;
    }

    public void setMaxValidVotes(String maxValidVotes) {
        this.maxValidVotes = maxValidVotes;
    }

    public void setValidYes(String validYes) {
        this.validYes = validYes;
    }

    public void setValidNo(String validNo) {
        this.validNo = validNo;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public void setChapterPosition(String chapterPosition) {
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

    public void setSchoolDivName(String schoolDivName) {
        this.schoolDivName = schoolDivName;
    }

    public void setSchoolDivAbb(String schoolDivAbb) {
        this.schoolDivAbb = schoolDivAbb;
    }

    public void setSchoolDivHasImage(int schoolDivHasImage) {
        this.schoolDivHasImage = schoolDivHasImage;
    }

    public void setSchoolDivImageLink(String schoolDivImageLink) {
        this.schoolDivImageLink = schoolDivImageLink;
    }

    public void setFeedbackType(int feedbackType) {
        this.feedbackType = feedbackType;
    }
}