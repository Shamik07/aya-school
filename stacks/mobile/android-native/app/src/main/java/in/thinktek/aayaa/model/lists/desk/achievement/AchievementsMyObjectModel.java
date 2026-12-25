package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementsMyObjectModel {
    @SerializedName("1")
    private final AchievementsMyPointsModel achievementsMyPointsModel;
    @SerializedName("2")
    private final List<AchievementsMyModel> listOfAchievementsMyModel;

    public AchievementsMyObjectModel(AchievementsMyPointsModel achievementsMyPointsModel,
                                     List<AchievementsMyModel> listOfAchievementsMyModel) {
        this.achievementsMyPointsModel = achievementsMyPointsModel;
        this.listOfAchievementsMyModel = listOfAchievementsMyModel;
    }

    public AchievementsMyPointsModel getAchievementsMyPointsModel() {
        return achievementsMyPointsModel;
    }

    public List<AchievementsMyModel> getListOfAchievementsMyModel() {
        return listOfAchievementsMyModel;
    }
}
