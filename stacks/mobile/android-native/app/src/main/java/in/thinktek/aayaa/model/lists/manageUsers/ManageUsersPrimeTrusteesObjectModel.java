package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeTrusteesObjectModel {
    @SerializedName("school_trustees")
    private final List<ManageUsersPrimeTrusteesModel> listOfManageUsersPrimeTrusteesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeTrusteesObjectModel(List<ManageUsersPrimeTrusteesModel> listOfManageUsersPrimeTrusteesModel,
                                               String errorMessage, boolean error) {
        this.listOfManageUsersPrimeTrusteesModel = listOfManageUsersPrimeTrusteesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeTrusteesModel> getListOfManageUsersPrimeTrusteesModel() {
        return listOfManageUsersPrimeTrusteesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
