package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeStudentsObjectModel {
    @SerializedName("school_students")
    private final List<ManageUsersPrimeStudentsModel> listOfManageUsersPrimeStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeStudentsObjectModel(List<ManageUsersPrimeStudentsModel> listOfManageUsersPrimeStudentsModel,
                                               String errorMessage, boolean error) {
        this.listOfManageUsersPrimeStudentsModel = listOfManageUsersPrimeStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeStudentsModel> getListOfManageUsersPrimeStudentsModel() {
        return listOfManageUsersPrimeStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
