package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubObjectModel {
    @SerializedName("1")
    private final List<ClubYoursModel> listOfClubYoursModel;
    @SerializedName("2")
    private final List<ClubOthersModel> listOfClubOthersModel;

    public ClubObjectModel(List<ClubYoursModel> listOfClubYoursModel, List<ClubOthersModel> listOfClubOthersModel) {
        this.listOfClubYoursModel = listOfClubYoursModel;
        this.listOfClubOthersModel = listOfClubOthersModel;
    }

    public List<ClubYoursModel> getListOfClubYoursModel() {
        return listOfClubYoursModel;
    }

    public List<ClubOthersModel> getListOfClubOthersModel() {
        return listOfClubOthersModel;
    }
}
