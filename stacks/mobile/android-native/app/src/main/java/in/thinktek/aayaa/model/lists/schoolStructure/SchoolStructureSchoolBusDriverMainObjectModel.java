package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusDriverMainObjectModel {
    @SerializedName("drivers")
    private final SchoolStructureSchoolBusDriverObjectModel schoolStructureSchoolBusDriverObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolStructureSchoolBusDriverMainObjectModel(SchoolStructureSchoolBusDriverObjectModel schoolStructureSchoolBusDriverObjectModel, String errorMessage, boolean error) {
        this.schoolStructureSchoolBusDriverObjectModel = schoolStructureSchoolBusDriverObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolStructureSchoolBusDriverObjectModel getSchoolStructureSchoolBusDriverObjectModel() {
        return schoolStructureSchoolBusDriverObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
