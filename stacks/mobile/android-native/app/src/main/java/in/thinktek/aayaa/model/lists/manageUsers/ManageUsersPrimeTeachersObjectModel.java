package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeTeachersObjectModel {
    @SerializedName("school_teachers")
    private final List<ManageUsersPrimeTeachersModel> listOfManageUsersPrimeTeachersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeTeachersObjectModel(List<ManageUsersPrimeTeachersModel> listOfManageUsersPrimeTeachersModel,
                                               String errorMessage, boolean error) {
        this.listOfManageUsersPrimeTeachersModel = listOfManageUsersPrimeTeachersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeTeachersModel> getListOfManageUsersPrimeTeachersModel() {
        return listOfManageUsersPrimeTeachersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
