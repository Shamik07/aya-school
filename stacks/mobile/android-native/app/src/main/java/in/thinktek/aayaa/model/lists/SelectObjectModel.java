package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SelectObjectModel {
    @SerializedName("select")
    private final List<SelectModel> listOfSelectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SelectObjectModel(List<SelectModel> listOfSelectModel, String errorMessage, boolean error) {
        this.listOfSelectModel = listOfSelectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SelectModel> getListOfSelectModel() {
        return listOfSelectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
