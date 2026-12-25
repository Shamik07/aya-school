package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class KidsAchievementsObjectModel {
    @SerializedName("achievements")
    private final List<KidsAchievementsModel> listOfKidsAchievementsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public KidsAchievementsObjectModel(List<KidsAchievementsModel> listOfKidsAchievementsModel, String errorMessage, boolean error) {
        this.listOfKidsAchievementsModel = listOfKidsAchievementsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<KidsAchievementsModel> getListOfKidsAchievementsModel() {
        return listOfKidsAchievementsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
