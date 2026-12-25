package in.thinktek.aayaa.model.lists.feedback.give;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackGiveObjectModel {
    @SerializedName("1")
    private final int canLeaveFeedback;
    @SerializedName("2")
    private final List<FeedbackGiveTodayPendingModel> listOfFeedbackGiveToday;
    @SerializedName("3")
    private final List<FeedbackGiveTodayPendingModel> listOfFeedbackGivePending;
    @SerializedName("4")
    private final List<FeedbackGiveDoubtsModel> listOfFeedbackGiveOpenDoubts;
    @SerializedName("5")
    private final List<FeedbackGiveDoubtsModel> listOfFeedbackGiveClosedDoubts;

    public FeedbackGiveObjectModel(int canLeaveFeedback,
                                   List<FeedbackGiveTodayPendingModel> listOfFeedbackGiveToday,
                                   List<FeedbackGiveTodayPendingModel> listOfFeedbackGivePending,
                                   List<FeedbackGiveDoubtsModel> listOfFeedbackGiveOpenDoubts,
                                   List<FeedbackGiveDoubtsModel> listOfFeedbackGiveClosedDoubts) {
        this.canLeaveFeedback = canLeaveFeedback;
        this.listOfFeedbackGiveToday = listOfFeedbackGiveToday;
        this.listOfFeedbackGivePending = listOfFeedbackGivePending;
        this.listOfFeedbackGiveOpenDoubts = listOfFeedbackGiveOpenDoubts;
        this.listOfFeedbackGiveClosedDoubts = listOfFeedbackGiveClosedDoubts;
    }

    public int getCanLeaveFeedback() {
        return canLeaveFeedback;
    }

    public List<FeedbackGiveTodayPendingModel> getListOfFeedbackGiveToday() {
        return listOfFeedbackGiveToday;
    }

    public List<FeedbackGiveTodayPendingModel> getListOfFeedbackGivePending() {
        return listOfFeedbackGivePending;
    }

    public List<FeedbackGiveDoubtsModel> getListOfFeedbackGiveOpenDoubts() {
        return listOfFeedbackGiveOpenDoubts;
    }

    public List<FeedbackGiveDoubtsModel> getListOfFeedbackGiveClosedDoubts() {
        return listOfFeedbackGiveClosedDoubts;
    }
}
