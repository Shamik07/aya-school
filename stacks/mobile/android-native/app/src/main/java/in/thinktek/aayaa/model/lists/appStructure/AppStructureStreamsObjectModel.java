package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureStreamsObjectModel {
    @SerializedName("app_structure_streams")
    private final List<AppStructureStreamsModel> listOfAppStructureStreamsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AppStructureStreamsObjectModel(List<AppStructureStreamsModel> listOfAppStructureStreamsModel, String errorMessage, boolean error) {
        this.listOfAppStructureStreamsModel = listOfAppStructureStreamsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AppStructureStreamsModel> getListOfAppStructureStreamsModel() {
        return listOfAppStructureStreamsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
