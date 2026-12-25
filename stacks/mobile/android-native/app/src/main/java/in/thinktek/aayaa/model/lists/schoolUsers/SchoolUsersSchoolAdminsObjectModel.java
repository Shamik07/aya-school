package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersSchoolAdminsObjectModel {
    @SerializedName("school_admins")
    private final List<SchoolUsersSchoolAdminsModel> listOfSchoolUsersSchoolAdminsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersSchoolAdminsObjectModel(List<SchoolUsersSchoolAdminsModel> listOfSchoolUsersSchoolAdminsModel,
                                              String errorMessage, boolean error) {
        this.listOfSchoolUsersSchoolAdminsModel = listOfSchoolUsersSchoolAdminsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolUsersSchoolAdminsModel> getListOfSchoolUsersSchoolAdminsModel() {
        return listOfSchoolUsersSchoolAdminsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
