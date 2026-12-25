package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseUnitsObjectModel {
    @SerializedName("app_structure_course_units")
    private final List<AppStructureCourseUnitsModel> listOfAppStructureCourseUnitsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureCourseUnitsObjectModel(List<AppStructureCourseUnitsModel> listOfAppStructureCourseUnitsModel, String errorMessage, boolean error) {
        this.listOfAppStructureCourseUnitsModel = listOfAppStructureCourseUnitsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureCourseUnitsModel> getListOfAppStructureCourseUnitsModel() {
        return listOfAppStructureCourseUnitsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
