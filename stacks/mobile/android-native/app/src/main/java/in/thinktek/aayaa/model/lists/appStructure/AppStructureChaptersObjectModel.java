package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureChaptersObjectModel {
    @SerializedName("app_structure_chapters")
    private final List<AppStructureChaptersModel> listOfAppStructureChaptersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureChaptersObjectModel(List<AppStructureChaptersModel> listOfAppStructureChaptersModel, String errorMessage, boolean error) {
        this.listOfAppStructureChaptersModel = listOfAppStructureChaptersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureChaptersModel> getListOfAppStructureChaptersModel() {
        return listOfAppStructureChaptersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
