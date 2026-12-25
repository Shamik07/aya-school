package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeExStudentsObjectModel {
    @SerializedName("school_ex_students")
    private final List<ManageUsersPrimeExStudentsModel> listOfManageUsersPrimeExStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeExStudentsObjectModel(List<ManageUsersPrimeExStudentsModel> listOfManageUsersPrimeExStudentsModel,
                                                 String errorMessage, boolean error) {
        this.listOfManageUsersPrimeExStudentsModel = listOfManageUsersPrimeExStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeExStudentsModel> getListOfManageUsersPrimeExStudentsModel() {
        return listOfManageUsersPrimeExStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
