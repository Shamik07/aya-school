package in.thinktek.aayaa.model.lists.api.log;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiLogObjectModel {
    @SerializedName("api_log")
    private final List<ApiLogModel> listOfApiLogModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ApiLogObjectModel(List<ApiLogModel> listOfApiLogModel, String errorMessage, boolean error) {
        this.listOfApiLogModel = listOfApiLogModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ApiLogModel> getListOfApiLogModel() {
        return listOfApiLogModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
