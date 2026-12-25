package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureDivisionMainObjectModel {
    @SerializedName("school_divisions")
    private final SchoolStructureDivisionObjectModel schoolStructureDivisionObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolStructureDivisionMainObjectModel(SchoolStructureDivisionObjectModel schoolStructureDivisionObjectModel, String errorMessage, boolean error) {
        this.schoolStructureDivisionObjectModel = schoolStructureDivisionObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolStructureDivisionObjectModel getSchoolStructureDivisionObjectModel() {
        return schoolStructureDivisionObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
