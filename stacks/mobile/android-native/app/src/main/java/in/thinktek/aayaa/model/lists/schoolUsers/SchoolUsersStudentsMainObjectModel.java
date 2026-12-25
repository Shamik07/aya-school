package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersStudentsMainObjectModel {
    @SerializedName("school_students")
    private final SchoolUsersStudentsObjectModel schoolUsersStudentsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersStudentsMainObjectModel(SchoolUsersStudentsObjectModel schoolUsersStudentsObjectModel, String errorMessage, boolean error) {
        this.schoolUsersStudentsObjectModel = schoolUsersStudentsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolUsersStudentsObjectModel getSchoolUsersStudentsObjectModel() {
        return schoolUsersStudentsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
