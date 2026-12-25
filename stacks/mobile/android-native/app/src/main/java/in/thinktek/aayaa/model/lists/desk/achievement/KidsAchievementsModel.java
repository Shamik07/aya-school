package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class KidsAchievementsModel {
    @SerializedName("1")
    private final String title;
    @SerializedName("2")
    private final int achievementHasImage;
    @SerializedName("3")
    private final String achievementImageLink;

    public KidsAchievementsModel(String title, int achievementHasImage, String achievementImageLink) {
        this.title = title;
        this.achievementHasImage = achievementHasImage;
        this.achievementImageLink = achievementImageLink;
    }

    public String getTitle() {
        return title;
    }

    public int getAchievementHasImage() {
        return achievementHasImage;
    }

    public String getAchievementImageLink() {
        return achievementImageLink;
    }
}
