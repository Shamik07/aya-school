package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusesObjectModel {
    @SerializedName("school_buses")
    private final List<SchoolStructureSchoolBusModel> listOfSchoolStructureSchoolBusModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolStructureSchoolBusesObjectModel(List<SchoolStructureSchoolBusModel> listOfSchoolStructureSchoolBusModel,
                                                 String errorMessage, boolean error) {
        this.listOfSchoolStructureSchoolBusModel = listOfSchoolStructureSchoolBusModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolStructureSchoolBusModel> getListOfSchoolStructureSchoolBusModel() {
        return listOfSchoolStructureSchoolBusModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
