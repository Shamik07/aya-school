package in.thinktek.aayaa.model.lists.schoolStructure.division;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class DivisionImagesObjectModel {
    @SerializedName("images")
    private final List<DivisionImagesModel> listOfDivisionImagesModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public DivisionImagesObjectModel(List<DivisionImagesModel> listOfDivisionImagesModels,
                                     String errorMessage, boolean error) {
        this.listOfDivisionImagesModels = listOfDivisionImagesModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<DivisionImagesModel> getListOfDivisionImagesModels() {
        return listOfDivisionImagesModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
