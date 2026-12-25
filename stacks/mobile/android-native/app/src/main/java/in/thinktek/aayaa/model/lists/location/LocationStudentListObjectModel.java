package in.thinktek.aayaa.model.lists.location;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LocationStudentListObjectModel {
    @SerializedName("location")
    private final List<LocationStudentListModel> listOfLocationStudentListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LocationStudentListObjectModel(List<LocationStudentListModel> listOfLocationStudentListModel, String errorMessage, boolean error) {
        this.listOfLocationStudentListModel = listOfLocationStudentListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LocationStudentListModel> getListOfLocationStudentListModel() {
        return listOfLocationStudentListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
