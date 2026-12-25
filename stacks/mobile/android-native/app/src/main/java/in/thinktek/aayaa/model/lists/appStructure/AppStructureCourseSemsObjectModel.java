package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseSemsObjectModel {
    @SerializedName("app_structure_course_sems")
    private final List<AppStructureCourseSemsModel> listOfAppStructureCourseSemsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureCourseSemsObjectModel(List<AppStructureCourseSemsModel> listOfAppStructureCourseSemsModel, String errorMessage, boolean error) {
        this.listOfAppStructureCourseSemsModel = listOfAppStructureCourseSemsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureCourseSemsModel> getListOfAppStructureCourseSemsModel() {
        return listOfAppStructureCourseSemsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
