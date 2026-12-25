package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizLeaderboardYouModel {
    @SerializedName("1")
    private final String rank;
    @SerializedName("2")
    private final int points;

    public QuizLeaderboardYouModel(String rank, int points) {
        this.rank = rank;
        this.points = points;
    }

    public String getRank() {
        return rank;
    }

    public int getPoints() {
        return points;
    }
}
