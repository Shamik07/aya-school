package in.thinktek.aayaa.model.lists.api.health;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiHealthObjectModel {
    @SerializedName("health")
    private final List<ApiHealthModel> listOfApiHealthModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ApiHealthObjectModel(List<ApiHealthModel> listOfApiHealthModel, String errorMessage, boolean error) {
        this.listOfApiHealthModel = listOfApiHealthModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ApiHealthModel> getListOfApiHealthModel() {
        return listOfApiHealthModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
