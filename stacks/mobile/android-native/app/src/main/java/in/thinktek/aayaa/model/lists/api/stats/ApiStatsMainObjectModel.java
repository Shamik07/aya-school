package in.thinktek.aayaa.model.lists.api.stats;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiStatsMainObjectModel {
    @SerializedName("stats")
    private final ApiStatsObjectModel apiStatsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ApiStatsMainObjectModel(ApiStatsObjectModel apiStatsObjectModel, String errorMessage, boolean error) {
        this.apiStatsObjectModel = apiStatsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ApiStatsObjectModel getApiStatsObjectModel() {
        return apiStatsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
