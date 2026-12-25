package in.thinktek.aayaa.model.lists.api.performance;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiPerformanceObjectModel {
    @SerializedName("1")
    private final List<ApiPerformanceHeadersModel> listOfApiPerformanceHeadersModel;
    @SerializedName("2")
    private final List<ApiPerformanceModel> listOfApiPerformanceModel;

    public ApiPerformanceObjectModel(List<ApiPerformanceHeadersModel> listOfApiPerformanceHeadersModel, List<ApiPerformanceModel> listOfApiPerformanceModel) {
        this.listOfApiPerformanceHeadersModel = listOfApiPerformanceHeadersModel;
        this.listOfApiPerformanceModel = listOfApiPerformanceModel;
    }

    public List<ApiPerformanceHeadersModel> getListOfApiPerformanceHeadersModel() {
        return listOfApiPerformanceHeadersModel;
    }

    public List<ApiPerformanceModel> getListOfApiPerformanceModel() {
        return listOfApiPerformanceModel;
    }
}
