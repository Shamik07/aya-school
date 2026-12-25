package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeSchoolAdminsObjectModel {
    @SerializedName("school_admins")
    private final List<ManageUsersPrimeSchoolAdminsModel> listOfManageUsersPrimeSchoolAdminsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimeSchoolAdminsObjectModel(List<ManageUsersPrimeSchoolAdminsModel> listOfManageUsersPrimeSchoolAdminsModel,
                                                   String errorMessage, boolean error) {
        this.listOfManageUsersPrimeSchoolAdminsModel = listOfManageUsersPrimeSchoolAdminsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimeSchoolAdminsModel> getListOfManageUsersPrimeSchoolAdminsModel() {
        return listOfManageUsersPrimeSchoolAdminsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
