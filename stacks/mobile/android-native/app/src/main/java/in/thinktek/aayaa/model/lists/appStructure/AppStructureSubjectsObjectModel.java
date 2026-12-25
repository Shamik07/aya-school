package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureSubjectsObjectModel {
    @SerializedName("app_structure_subjects")
    private final List<AppStructureSubjectsModel> listOfAppStructureSubjectsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureSubjectsObjectModel(List<AppStructureSubjectsModel> listOfAppStructureSubjectsModel, String errorMessage, boolean error) {
        this.listOfAppStructureSubjectsModel = listOfAppStructureSubjectsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureSubjectsModel> getListOfAppStructureSubjectsModel() {
        return listOfAppStructureSubjectsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
