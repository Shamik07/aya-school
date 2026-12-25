package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersUsersObjectModel {
    @SerializedName("users")
    private final List<ManageUsersUsersModel> listOfManageUsersUsersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersUsersObjectModel(List<ManageUsersUsersModel> listOfManageUsersUsersModel, String errorMessage, boolean error) {
        this.listOfManageUsersUsersModel = listOfManageUsersUsersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersUsersModel> getListOfManageUsersUsersModel() {
        return listOfManageUsersUsersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
