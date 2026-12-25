package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersGuardiansMainObjectModel {
    @SerializedName("school_guardians")
    private final SchoolUsersGuardiansObjectModel schoolUsersGuardiansObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersGuardiansMainObjectModel(SchoolUsersGuardiansObjectModel schoolUsersGuardiansObjectModel, String errorMessage, boolean error) {
        this.schoolUsersGuardiansObjectModel = schoolUsersGuardiansObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolUsersGuardiansObjectModel getSchoolUsersGuardiansObjectModel() {
        return schoolUsersGuardiansObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
