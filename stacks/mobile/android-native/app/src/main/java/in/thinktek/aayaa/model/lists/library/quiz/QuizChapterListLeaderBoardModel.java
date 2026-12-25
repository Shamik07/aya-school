package in.thinktek.aayaa.model.lists.library.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizChapterListLeaderBoardModel {
    @SerializedName("1")
    private final String leaderBoardImageLink;
    @SerializedName("2")
    private final String rankUserMessage;
    @SerializedName("3")
    private final String rankOneMessage;

    public QuizChapterListLeaderBoardModel(String leaderBoardImageLink, String rankUserMessage, String rankOneMessage) {
        this.leaderBoardImageLink = leaderBoardImageLink;
        this.rankUserMessage = rankUserMessage;
        this.rankOneMessage = rankOneMessage;
    }

    public String getLeaderBoardImageLink() {
        return leaderBoardImageLink;
    }

    public String getRankUserMessage() {
        return rankUserMessage;
    }

    public String getRankOneMessage() {
        return rankOneMessage;
    }
}
