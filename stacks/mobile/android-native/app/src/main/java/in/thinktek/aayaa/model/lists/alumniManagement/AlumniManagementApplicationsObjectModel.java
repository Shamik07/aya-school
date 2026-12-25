package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementApplicationsObjectModel {
    @SerializedName("applications")
    private final List<AlumniManagementApplicationsModel> listOfAlumniManagementApplicationsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AlumniManagementApplicationsObjectModel(List<AlumniManagementApplicationsModel> listOfAlumniManagementApplicationsModel, String errorMessage, boolean error) {
        this.listOfAlumniManagementApplicationsModel = listOfAlumniManagementApplicationsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AlumniManagementApplicationsModel> getListOfAlumniManagementApplicationsModel() {
        return listOfAlumniManagementApplicationsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
