package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeStaffObjectModel {
    @SerializedName("school_staff")
    private final List<ManageUsersPrimeStaffModel> manageUsersPrimeStaffModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeStaffObjectModel(List<ManageUsersPrimeStaffModel> manageUsersPrimeStaffModel,
                                            String errorMessage, boolean error) {
        this.manageUsersPrimeStaffModel = manageUsersPrimeStaffModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeStaffModel> getManageUsersPrimeStaffModel() {
        return manageUsersPrimeStaffModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
