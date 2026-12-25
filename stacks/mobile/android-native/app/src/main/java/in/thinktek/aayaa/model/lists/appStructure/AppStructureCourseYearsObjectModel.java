package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseYearsObjectModel {
    @SerializedName("app_structure_course_years")
    private final List<AppStructureCourseYearsModel> listOfAppStructureCourseYearsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureCourseYearsObjectModel(List<AppStructureCourseYearsModel> listOfAppStructureCourseYearsModel,
                                              String errorMessage, boolean error) {
        this.listOfAppStructureCourseYearsModel = listOfAppStructureCourseYearsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureCourseYearsModel> getListOfAppStructureCourseYearsModel() {
        return listOfAppStructureCourseYearsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
