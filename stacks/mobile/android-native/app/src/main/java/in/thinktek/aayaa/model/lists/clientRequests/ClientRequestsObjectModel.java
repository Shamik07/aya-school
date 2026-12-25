package in.thinktek.aayaa.model.lists.clientRequests;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClientRequestsObjectModel {
    @SerializedName("client_requests")
    private final List<ClientRequestsModel> clientRequestsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClientRequestsObjectModel(List<ClientRequestsModel> clientRequestsModel,
                                     String errorMessage, boolean error) {
        this.clientRequestsModel = clientRequestsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ClientRequestsModel> getClientRequestsModel() {
        return clientRequestsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
