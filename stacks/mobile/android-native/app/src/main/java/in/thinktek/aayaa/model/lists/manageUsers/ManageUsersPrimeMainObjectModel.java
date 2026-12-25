package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeMainObjectModel {
    @SerializedName("main_users")
    private final List<ManageUsersPrimeMainModel> listOfManageUsersPrimeMainModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeMainObjectModel(List<ManageUsersPrimeMainModel> listOfManageUsersPrimeMainModel,
                                           String errorMessage, boolean error) {
        this.listOfManageUsersPrimeMainModel = listOfManageUsersPrimeMainModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeMainModel> getListOfManageUsersPrimeMainModel() {
        return listOfManageUsersPrimeMainModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
