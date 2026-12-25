package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentAppsObjectModel {
    @SerializedName("manage_content_apps")
    private final List<ManageContentAppsModel> listOfManageContentAppsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentAppsObjectModel(List<ManageContentAppsModel> listOfManageContentAppsModel, String errorMessage, boolean error) {
        this.listOfManageContentAppsModel = listOfManageContentAppsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentAppsModel> getListOfManageContentAppsModel() {
        return listOfManageContentAppsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
