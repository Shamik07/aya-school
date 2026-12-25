package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCoursesObjectModel {
    @SerializedName("app_structure_courses")
    private final List<AppStructureCoursesModel> listOfAppStructureCoursesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureCoursesObjectModel(List<AppStructureCoursesModel> listOfAppStructureCoursesModel,
                                          String errorMessage, boolean error) {
        this.listOfAppStructureCoursesModel = listOfAppStructureCoursesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureCoursesModel> getListOfAppStructureCoursesModel() {
        return listOfAppStructureCoursesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
