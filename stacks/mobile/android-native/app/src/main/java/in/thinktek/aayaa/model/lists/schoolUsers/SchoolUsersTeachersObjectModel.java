package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersTeachersObjectModel {
    @SerializedName("school_teachers")
    private final List<SchoolUsersTeachersModel> listOfSchoolUsersTeachersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersTeachersObjectModel(List<SchoolUsersTeachersModel> listOfSchoolUsersTeachersModel,
                                          String errorMessage, boolean error) {
        this.listOfSchoolUsersTeachersModel = listOfSchoolUsersTeachersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolUsersTeachersModel> getListOfSchoolUsersTeachersModel() {
        return listOfSchoolUsersTeachersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
