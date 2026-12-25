package in.thinktek.aayaa.model.lists.manageSchools;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSchoolsGuestSchoolsObjectModel {
    @SerializedName("manage_schools_guest_schools")
    private final List<ManageSchoolsGuestSchoolsModel> listOfManageSchoolsGuestSchoolsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageSchoolsGuestSchoolsObjectModel(List<ManageSchoolsGuestSchoolsModel> listOfManageSchoolsGuestSchoolsModel, String errorMessage, boolean error) {
        this.listOfManageSchoolsGuestSchoolsModel = listOfManageSchoolsGuestSchoolsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageSchoolsGuestSchoolsModel> getListOfManageSchoolsGuestSchoolsModel() {
        return listOfManageSchoolsGuestSchoolsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}

