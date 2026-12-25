package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersExStudentsMainObjectModel {
    @SerializedName("school_ex_students")
    private final SchoolUsersExStudentsObjectModel schoolUsersExStudentsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersExStudentsMainObjectModel(SchoolUsersExStudentsObjectModel schoolUsersExStudentsObjectModel, String errorMessage, boolean error) {
        this.schoolUsersExStudentsObjectModel = schoolUsersExStudentsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolUsersExStudentsObjectModel getSchoolUsersExStudentsObjectModel() {
        return schoolUsersExStudentsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
