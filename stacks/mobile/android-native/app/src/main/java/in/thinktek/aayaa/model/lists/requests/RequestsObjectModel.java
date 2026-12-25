package in.thinktek.aayaa.model.lists.requests;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class RequestsObjectModel {
    @SerializedName("requests")
    private final List<RequestsModel> RequestsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public RequestsObjectModel(List<RequestsModel> RequestsModel,
                               String errorMessage, boolean error) {
        this.RequestsModel = RequestsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<RequestsModel> getRequestsModel() {
        return RequestsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
