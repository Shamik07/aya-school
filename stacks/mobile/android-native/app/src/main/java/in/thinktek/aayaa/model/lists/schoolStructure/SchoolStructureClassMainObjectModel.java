package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassMainObjectModel {
    @SerializedName("school_classes")
    private final SchoolStructureClassObjectModel schoolStructureClassObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolStructureClassMainObjectModel(SchoolStructureClassObjectModel schoolStructureClassObjectModel, String errorMessage, boolean error) {
        this.schoolStructureClassObjectModel = schoolStructureClassObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolStructureClassObjectModel getSchoolStructureClassObjectModel() {
        return schoolStructureClassObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
