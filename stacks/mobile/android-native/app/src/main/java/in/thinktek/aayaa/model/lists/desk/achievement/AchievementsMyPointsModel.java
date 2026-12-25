package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementsMyPointsModel {
    @SerializedName("1")
    private final int achievementRankingHasImage;
    @SerializedName("2")
    private final String achievementRankingImageLink;
    @SerializedName("3")
    private final String achievementRankingAbb;
    @SerializedName("4")
    private final String achievementRankingRank;
    @SerializedName("5")
    private final String achievementRankingPoints;

    public AchievementsMyPointsModel(int achievementRankingHasImage, String achievementRankingImageLink,
                                     String achievementRankingAbb, String achievementRankingRank,
                                     String achievementRankingPoints) {
        this.achievementRankingHasImage = achievementRankingHasImage;
        this.achievementRankingImageLink = achievementRankingImageLink;
        this.achievementRankingAbb = achievementRankingAbb;
        this.achievementRankingRank = achievementRankingRank;
        this.achievementRankingPoints = achievementRankingPoints;
    }

    public int getAchievementRankingHasImage() {
        return achievementRankingHasImage;
    }

    public String getAchievementRankingImageLink() {
        return achievementRankingImageLink;
    }

    public String getAchievementRankingAbb() {
        return achievementRankingAbb;
    }

    public String getAchievementRankingRank() {
        return achievementRankingRank;
    }

    public String getAchievementRankingPoints() {
        return achievementRankingPoints;
    }
}
