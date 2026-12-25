package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementYearObjectModel {
    @SerializedName("school_years")
    private final List<AlumniManagementYearModel> listOfAlumniManagementYearModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AlumniManagementYearObjectModel(List<AlumniManagementYearModel> listOfAlumniManagementYearModel, String errorMessage, boolean error) {
        this.listOfAlumniManagementYearModel = listOfAlumniManagementYearModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AlumniManagementYearModel> getListOfAlumniManagementYearModel() {
        return listOfAlumniManagementYearModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
