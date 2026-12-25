package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersStaffObjectModel {
    @SerializedName("school_staff")
    private final List<SchoolUsersStaffModel> listOfSchoolUsersStaffModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersStaffObjectModel(List<SchoolUsersStaffModel> listOfSchoolUsersStaffModel,
                                       String errorMessage, boolean error) {
        this.listOfSchoolUsersStaffModel = listOfSchoolUsersStaffModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolUsersStaffModel> getListOfSchoolUsersStaffModel() {
        return listOfSchoolUsersStaffModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
