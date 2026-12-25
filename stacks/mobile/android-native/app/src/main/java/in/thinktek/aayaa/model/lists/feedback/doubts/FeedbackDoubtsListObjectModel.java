package in.thinktek.aayaa.model.lists.feedback.doubts;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackDoubtsListObjectModel {
    @SerializedName("1")
    private final List<FeedbackDoubtsListModel> listOfFeedbackDoubtsListModel;
    @SerializedName("2")
    private final int evaluation;
    @SerializedName("3")
    private final int numberOfDoubts;
    @SerializedName("4")
    private final int numberOfActiveDoubts;
    @SerializedName("5")
    private final int feedbackIsExpired;
    @SerializedName("6")
    private final String feedbackExpiryDateTag;
    @SerializedName("7")
    private final int startTimeMilli;

    public FeedbackDoubtsListObjectModel(List<FeedbackDoubtsListModel> listOfFeedbackDoubtsListModel,
                                         int evaluation, int numberOfDoubts, int numberOfActiveDoubts,
                                         int feedbackIsExpired, String feedbackExpiryDateTag,
                                         int startTimeMilli) {
        this.listOfFeedbackDoubtsListModel = listOfFeedbackDoubtsListModel;
        this.evaluation = evaluation;
        this.numberOfDoubts = numberOfDoubts;
        this.numberOfActiveDoubts = numberOfActiveDoubts;
        this.feedbackIsExpired = feedbackIsExpired;
        this.feedbackExpiryDateTag = feedbackExpiryDateTag;
        this.startTimeMilli = startTimeMilli;
    }

    public List<FeedbackDoubtsListModel> getListOfFeedbackDoubtsListModel() {
        return listOfFeedbackDoubtsListModel;
    }

    public int getEvaluation() {
        return evaluation;
    }

    public int getNumberOfDoubts() {
        return numberOfDoubts;
    }

    public int getNumberOfActiveDoubts() {
        return numberOfActiveDoubts;
    }

    public int getFeedbackIsExpired() {
        return feedbackIsExpired;
    }

    public String getFeedbackExpiryDateTag() {
        return feedbackExpiryDateTag;
    }

    public int getStartTimeMilli() {
        return startTimeMilli;
    }
}
