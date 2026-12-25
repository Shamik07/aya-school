package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeGuardiansObjectModel {
    @SerializedName("school_guardians")
    private final List<ManageUsersPrimeGuardiansModel> listOfManageUsersPrimeGuardiansModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeGuardiansObjectModel(List<ManageUsersPrimeGuardiansModel> listOfManageUsersPrimeGuardiansModel,
                                                String errorMessage, boolean error) {
        this.listOfManageUsersPrimeGuardiansModel = listOfManageUsersPrimeGuardiansModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeGuardiansModel> getListOfManageUsersPrimeGuardiansModel() {
        return listOfManageUsersPrimeGuardiansModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
