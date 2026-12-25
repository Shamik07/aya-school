package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeUsersObjectModel {
    @SerializedName("users")
    private final List<ManageUsersPrimeUsersModel> listOfManageUsersPrimeUsersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeUsersObjectModel(List<ManageUsersPrimeUsersModel> listOfManageUsersPrimeUsersModel,
                                            String errorMessage, boolean error) {
        this.listOfManageUsersPrimeUsersModel = listOfManageUsersPrimeUsersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeUsersModel> getListOfManageUsersPrimeUsersModel() {
        return listOfManageUsersPrimeUsersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
