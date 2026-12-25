package in.thinktek.aayaa.model.lists.manageSchools;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSchoolsPrimeSchoolsObjectModel {
    @SerializedName("manage_schools_prime_schools")
    private final List<ManageSchoolsPrimeSchoolsModel> listOfManageSchoolsPrimeSchoolsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageSchoolsPrimeSchoolsObjectModel(List<ManageSchoolsPrimeSchoolsModel> listOfManageSchoolsPrimeSchoolsModel, String errorMessage, boolean error) {
        this.listOfManageSchoolsPrimeSchoolsModel = listOfManageSchoolsPrimeSchoolsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageSchoolsPrimeSchoolsModel> getListOfManageSchoolsPrimeSchoolsModel() {
        return listOfManageSchoolsPrimeSchoolsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
