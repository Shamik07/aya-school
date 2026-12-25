package in.thinktek.aayaa.model.lists.api.performance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class ApiPerformanceHeadersModel {
    @SerializedName("1")
    public String apiParentName;

    public ApiPerformanceHeadersModel(String apiParentName) {
        this.apiParentName = apiParentName;
    }

    public String getApiParentName() {
        return apiParentName;
    }
}