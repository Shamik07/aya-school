package in.thinktek.aayaa.model.lists.subscription;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClientNotesObjectModel {
    @SerializedName("notes")
    private final List<ClientNotesModel> listOfClientNotesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClientNotesObjectModel(List<ClientNotesModel> listOfClientNotesModel, String errorMessage, boolean error) {
        this.listOfClientNotesModel = listOfClientNotesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ClientNotesModel> getListOfClientNotesModel() {
        return listOfClientNotesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
