package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementsMyMainObjectModel {
    @SerializedName("achievements")
    private final AchievementsMyObjectModel achievementsMyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AchievementsMyMainObjectModel(AchievementsMyObjectModel achievementsMyObjectModel, String errorMessage, boolean error) {
        this.achievementsMyObjectModel = achievementsMyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AchievementsMyObjectModel getAchievementsMyObjectModel() {
        return achievementsMyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
