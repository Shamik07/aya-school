package in.thinktek.aayaa.model.lists.api.performance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiPerformanceMainObjectModel {
    @SerializedName("performance")
    private final ApiPerformanceObjectModel apiPerformanceObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ApiPerformanceMainObjectModel(ApiPerformanceObjectModel apiPerformanceObjectModel, String errorMessage, boolean error) {
        this.apiPerformanceObjectModel = apiPerformanceObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ApiPerformanceObjectModel getApiPerformanceObjectModel() {
        return apiPerformanceObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
