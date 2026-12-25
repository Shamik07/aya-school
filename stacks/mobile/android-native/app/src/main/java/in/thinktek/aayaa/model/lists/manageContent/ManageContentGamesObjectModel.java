package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGamesObjectModel {
    @SerializedName("manage_content_games")
    private final List<ManageContentGamesModel> listOfManageContentGamesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentGamesObjectModel(List<ManageContentGamesModel> listOfManageContentGamesModel, String errorMessage, boolean error) {
        this.listOfManageContentGamesModel = listOfManageContentGamesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentGamesModel> getListOfManageContentGamesModel() {
        return listOfManageContentGamesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
