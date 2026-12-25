package in.thinktek.aayaa.model.lists.api.stats;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiStatsObjectModel {
    @SerializedName("1")
    private final List<ApiStatsHeadersModel> listOfApiStatsHeadersModel;
    @SerializedName("2")
    private final List<ApiStatsModel> listOfApiStatsModel;

    public ApiStatsObjectModel(List<ApiStatsHeadersModel> listOfApiStatsHeadersModel, List<ApiStatsModel> listOfApiStatsModel) {
        this.listOfApiStatsHeadersModel = listOfApiStatsHeadersModel;
        this.listOfApiStatsModel = listOfApiStatsModel;
    }

    public List<ApiStatsHeadersModel> getListOfApiStatsHeadersModel() {
        return listOfApiStatsHeadersModel;
    }

    public List<ApiStatsModel> getListOfApiStatsModel() {
        return listOfApiStatsModel;
    }
}
